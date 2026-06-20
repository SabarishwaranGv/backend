package com.matrimony.user_service.dto;


public class UserDTO {

    private Long id;
    private String username;
    private String fullName;
    private String gender;
    private int age;
    private String occupation;
    private String city;
    private String interests;
    private String phone;
    private String photo;
    private String bioPdf;
    

    public UserDTO() {}

    public UserDTO(Long id, String username, String fullName, String gender,
                   int age, String occupation, String city, String interests,
                   String phone, String photo, String bioPdf) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.gender = gender;
        this.age = age;
        this.occupation = occupation;
        this.city = city;
        this.interests = interests;
        this.phone = phone;
        this.photo = photo;
        this.bioPdf = bioPdf;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getInterests() { return interests; }
    public void setInterests(String interests) { this.interests = interests; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }

    public String getBioPdf() { return bioPdf; }
    public void setBioPdf(String bioPdf) { this.bioPdf = bioPdf; }
}