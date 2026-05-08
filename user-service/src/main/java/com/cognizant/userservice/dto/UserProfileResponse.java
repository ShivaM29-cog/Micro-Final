//package com.cognizant.userservice.dto;
//
//import com.cognizant.userservice.entity.User;
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//public class UserProfileResponse {
//    private Integer userId;
//    private String firstName;
//    private String lastName;
//    private String email;
//    private String address;
//    private String contactInfo;
//    private String status;
//}

package com.cognizant.userservice.dto;

import com.cognizant.userservice.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
    private Integer userId;
    private String name; // Note: Your User entity uses 'name', but DTO had 'firstName/lastName'
    private String email;
    private String address;
    private String contactInfo;
    private String status;

    // Add this constructor to fix the "Cannot resolve constructor" error
    public UserProfileResponse(User user) {
        this.userId = user.getUserID();
        this.name = user.getName();
        this.email = user.getEmail();
        this.address = user.getAddress();
        this.contactInfo = user.getContactInfo();
        this.status = user.getStatus();
    }
}
