package api.dto.card;

import api.dto.user.Role;

import java.time.LocalDate;

public class CreateUserRequest {
    private String firstname;
    private String lastname;
    private LocalDate birthDate;
    private String email;
    private String password;
    private Role role;

    public CreateUserRequest(String firstname, String lastname, LocalDate birthDate, String email, String password, Role role) {
        this.firstname = firstname;
        this.lastname = lastname;
        this.birthDate = birthDate;
        this.email = email;
        this.password = password;
        this.role = role;
    }



    public String getFirstname() {
        return firstname;
    }

    public String getLastname() {
        return lastname;
    }


    public LocalDate getBirthDate() {
        return birthDate;
    }


    public String getEmail() {
        return email;
    }


    public String getPassword() {
        return password;
    }


    public Role getRole() {
        return role;
    }

}
