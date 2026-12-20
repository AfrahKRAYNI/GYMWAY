package fr.episen.gymway.access.repository;

import fr.episen.gymway.access.domain.QrToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QrTokenRepository extends JpaRepository<QrToken, String> {}