package com.priyanka.ecommerce_api.model.dto.request;


import com.priyanka.ecommerce_api.model.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotNull(message = "First Name is required!")
    @Size(min = 3,max = 40, message = "First Name should be between 3 and 40 characters")
    private String firstName;

    @NotNull(message = "Last Name is required!")
    @Size(min = 3,max = 40, message = "Last Name should be between 3 and 40 characters")
    private String lastName;

    @NotNull(message = "Email is required!")
    @Email(message = "Valid email is required!")
    private String email;

    @NotNull(message = "Password is required!")
    @Size(min = 6,message = "Password should be atleast 6 characters")
    private String password;

    @NotNull(message = "Role is required!")
    private UserRole role;

}
