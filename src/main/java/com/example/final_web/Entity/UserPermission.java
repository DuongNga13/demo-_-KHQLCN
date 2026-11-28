package com.example.final_web.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "user_permissions",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "module_key"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "permission_id")
    private Integer permissionId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "module_key", nullable = false, length = 50)
    private String moduleKey;

    @Column(name = "can_create", nullable = false)
    @Builder.Default
    private Boolean canCreate = Boolean.FALSE;

    @Column(name = "can_edit", nullable = false)
    @Builder.Default
    private Boolean canEdit = Boolean.FALSE;

    @Column(name = "can_delete", nullable = false)
    @Builder.Default
    private Boolean canDelete = Boolean.FALSE;
}
