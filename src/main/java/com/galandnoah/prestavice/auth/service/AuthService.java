package com.galandnoah.prestavice.auth.service;

import com.galandnoah.prestavice.artisan.entity.Artisan;
import com.galandnoah.prestavice.artisan.repository.ArtisanRepository;
import com.galandnoah.prestavice.auth.dto.*;
import com.galandnoah.prestavice.auth.entity.Role;
import com.galandnoah.prestavice.auth.entity.User;
import com.galandnoah.prestavice.auth.entity.UserRole;
import com.galandnoah.prestavice.auth.mapper.UserMapper;
import com.galandnoah.prestavice.auth.repository.RoleRepository;
import com.galandnoah.prestavice.auth.repository.UserRepository;
import com.galandnoah.prestavice.security.jwt.JwtUtils;
import com.galandnoah.prestavice.security.service.UserDetailsImpl;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final ArtisanRepository artisanRepository;
    private final UserMapper userMapper;

    @Transactional
    public RegisterResponse register(RegisterRequest request){
        log.info("Enregistrement d'un nouvel utilisateur avec pour email: {}", request.getEmail());
            if (userRepository.existsByEmail(request.getEmail()))
            {
                log.warn("User with email already exist");
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cette email est deja prise");
            }

            //Generate bcrypt password
        String hashedPassword = encoder.encode(request.getPassword());

            //Define User instance, then set new value
        User user = User.builder()
                .lastname(request.getLastname())
                .firstname(request.getFirstname())
                .password(hashedPassword)
                .email(request.getEmail())
                .isActive(true)
                .build();

        //Set default role to ROLE_USER
        Role userRole = roleRepository.findByName(UserRole.ROLE_USER)
                .orElseThrow(()-> new RuntimeException("Error: Role is not found"));

        Set<Role> roles = new HashSet<>();
        roles.add(userRole);
        user.setRoles(roles);

        if (request.getRole() != null && request.getRole() != UserRole.ROLE_USER)
        {
            Role role = roleRepository.findByName(request.getRole())
                            .orElseThrow(()-> new RuntimeException("Error: Role is not found"));
            roles.add(role);
        }

        // save user
         User saved =    userRepository.save(user);

            // return response DTO
        RegisterResponse registerResponse = RegisterResponse.builder()
                .id(saved.getId())
                .lastname(saved.getLastname())
                .firstname(saved.getFirstname())
                .email(saved.getEmail())
                .build();
        
        log.info("New user registered with success");
        
        
        return registerResponse;
    }

    @Transactional
    public LoginResponse login(LoginRequest request)
    {
        //Check if a user with  this email was registered
        userRepository.findByEmail(request.getEmail())
                .orElseThrow(()-> new RuntimeException("Adresse e-mail introuvable, veuillez vous inscrire"));

        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword());
        Authentication authentication = authenticationManager.authenticate(token);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        log.info("User logged in");
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String jwt = jwtUtils.generateJwtToken(userDetails);

        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return LoginResponse.builder()
                .lastname(userDetails.getLastname())
                .firstname(userDetails.getFirstname())
                .accessToken(jwt)
                .roles(roles)
                .tokenType("Bearer")
                .email(userDetails.getEmail())
                .build();
    }

    @Transactional
    public UserResponse getUser()
    {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();


        long userId = userDetails.getId();

        User user = userRepository.findById(userId)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Email not found"));

        Artisan artisan = null;


        if (user.getRoles().stream().toList().contains(roleRepository.findByName(UserRole.ROLE_ARTISAN).orElseThrow(()-> new RuntimeException("Role not found"))))
        {
            artisan = artisanRepository.findByUser(user)
                    .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucun compte artisan associé"));
        }

        UserResponse response =  UserResponse.builder()
                .id(userId)
                .firstname(user.getFirstname())
                .lastname(user.getLastname())
                .email(user.getEmail())
                .phoneNumber(artisan != null ? artisan.getPhoneNumber() : null)
                .city(artisan != null ? artisan.getCity() : null)
                .service(artisan != null ? artisan.getService() : null)
                .bio(artisan != null ? artisan.getBio() : null)
                .isCertified(artisan != null ?artisan.getIsCertified() : null)
                .isActive(user.isActive())
                .roles(user.getRoles().stream().map(Role::getName).toList())
                .build();
        log.info("User {} logged in", response);
        return response;
    }

    // GET ALL USERS
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    // GET USER BY ID
    public UserResponse getUserById(long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));

        return userMapper
                .toResponse(user);
    }

    // UPDATE USER (profil)
    @Transactional
    public UserResponse update(long id, UpdateUserRequest request) {
        log.info("Mise à jour du profil utilisateur {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));

        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cette email est déjà prise");
        }

        if (request.getFirstname() != null) user.setFirstname(request.getFirstname());
        if (request.getLastname() != null) user.setLastname(request.getLastname());
        if (request.getEmail() != null) user.setEmail(request.getEmail());

        User updated = userRepository.save(user);
        log.info("Utilisateur {} mis à jour avec succès", id);

        return userMapper.toResponse(updated);
    }

    // CHANGE PASSWORD
    @Transactional
    public void changePassword(long id, ChangePasswordRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));

        if (!encoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ancien mot de passe incorrect");
        }

        user.setPassword(encoder.encode(request.getNewPassword()));
        userRepository.save(user);
        log.info("Mot de passe modifié pour l'utilisateur {}", id);
    }

    // DEACTIVATE (soft delete)
    @Transactional
    public void deactivate( long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));

        user.setActive(false);
        userRepository.save(user);
        log.info("Utilisateur {} désactivé", id);
    }

    // DELETE (hard delete)
    public void delete( long id) {
        if (!userRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable");
        }
        userRepository.deleteById(id);
        log.info("Utilisateur {} supprimé définitivement", id);
    }
}
