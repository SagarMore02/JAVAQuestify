package com.questify.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class OrganizerOrganizationId implements Serializable {

    @Column(name = "organizerID")
    private Long organizerID;

    @Column(name = "organizationID")
    private Long organizationID;
}
