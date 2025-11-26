package com.animesh.JobPortal.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "permissions")
@Data
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "action_name")
    private String name;

    @Column(name = "description")
    private String description;


    @Column(name = "method")
    private String method;

    @Column(name = "base_url")
    private String baseUrl;

    @Column(name = "is_active")
    private boolean isActive = true;

    @Column(name = "created_at")
    @CreationTimestamp
    private Date createdAt;

    @LastModifiedDate
    private LocalDateTime modifiedAt;

    @ManyToMany(mappedBy = "rolePermissions")
    private List<Role> roles;

}
