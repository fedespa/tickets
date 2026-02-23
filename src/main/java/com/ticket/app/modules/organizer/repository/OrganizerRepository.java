package com.ticket.app.modules.organizer.repository;

import com.ticket.app.modules.organizer.model.OrganizerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrganizerRepository extends JpaRepository<OrganizerProfile, Long> {
}
