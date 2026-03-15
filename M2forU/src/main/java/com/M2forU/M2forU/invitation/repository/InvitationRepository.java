package com.M2forU.M2forU.invitation.repository;

import com.M2forU.M2forU.invitation.model.Invitation;
import com.M2forU.M2forU.invitation.model.InvitationStatus;
import com.M2forU.M2forU.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvitationRepository extends JpaRepository<Invitation, Long> {
    List<Invitation> findByReceiverAndStatus(User receiver, InvitationStatus status);

    List<Invitation> findByPropertyIdOrderByCreatedAtDesc(Long propertyId);

    List<Invitation> findByPropertyIdAndStatusOrderByCreatedAtDesc(Long propertyId, InvitationStatus status);
}