package com.v2.portalnewversion;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "USERS")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @JsonProperty("userName")
    @JsonAlias({"username", "user_name"})
    @Column(name = "USERNAME", nullable = false, unique = true)
    private String userName;

    @JsonProperty("userId")
    @JsonAlias({"userid", "user_id"})
    @Column(name = "USERID", nullable = false, unique = true)
    private String userId;

    @JsonProperty("password")
    @Column(name = "PASSWORD", nullable = false)
    private String password;

    @JsonProperty("email")
    @JsonAlias({"userEmail", "user_email"})
    @Column(name = "EMAIL", nullable = false, unique = true)
    private String email;

    @JsonProperty("secretKey")
    @JsonAlias({"secret_key", "secret"})
    @Column(name = "SECRET_KEY", nullable = false)
    private String secretKey;

    @JsonProperty("status")
    @JsonAlias({"userStatus", "state"})
    @Column(name = "STATUS", nullable = false)
    private String status = "pending";

    @JsonProperty("selectRole")
    @JsonAlias({"role", "select_role"})
    @Column(name = "ROLE", nullable = false)
    private String selectRole;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public String getSelectRole() {
        return selectRole;
    }

    public void setSelectRole(String selectRole) {
        this.selectRole = selectRole;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
