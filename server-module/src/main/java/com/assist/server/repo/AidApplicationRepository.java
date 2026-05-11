package com.assist.server.repo;

import com.assist.server.model.AidApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AidApplicationRepository extends JpaRepository<AidApplication, Long> {

    boolean existsByUserIdAndOfferId(Long userId, Long offerId);

    List<AidApplication> findByUserFirebaseUidOrderByUpdatedAtDesc(String firebaseUid);
}
