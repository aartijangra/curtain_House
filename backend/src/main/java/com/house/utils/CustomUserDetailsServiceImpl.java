package com.house.utils;


import com.common_lib.utils.security_utils.CustomUserDetailsService;
import com.house.entity.Admin;
import com.house.entity.Retailer;
import com.house.entity.UserEntity;
import com.house.repository.AdminRepository;
import com.house.repository.RetailerRepository;
import com.house.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomUserDetailsServiceImpl implements CustomUserDetailsService {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final RetailerRepository retailerRepository;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (username != null && username.startsWith("Rid_")){
            Retailer retailerByRetailerId = retailerRepository.findRetailerByRetailerId(username);
            if (retailerByRetailerId == null) throw new UsernameNotFoundException("Retailer Not found with this retailer id: "+username);
            return User.builder()
                    .username(retailerByRetailerId.getRetailerId())
                    .password(retailerByRetailerId.getPassword())
                    .roles("RETAILER")
                    .build();

        }
        else if ((username != null && username.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))){
            UserEntity userByEmail = userRepository.findByEmail(username);
            if (userByEmail == null) throw new UsernameNotFoundException("User not found with email: "+username);
            return User.builder()
                    .username(userByEmail.getEmail())
                    .password(userByEmail.getPassword())
                    .roles(String.valueOf(userByEmail.getRole()))
                    .build();
        }
        Admin admin = adminRepository.findByUsername(username);
        if (admin == null) throw new UsernameNotFoundException("There is admin created with this username: "+username);
        return User.builder()
                .username(admin.getUsername())
                .password(admin.getPassword())
                .roles("ADMIN")
                .build();


    }
}
