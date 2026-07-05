package be_springboot.admin;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AdminUserDto {
    private String id;
    private String username;
    private String role;
    private int favouritesCount;
}