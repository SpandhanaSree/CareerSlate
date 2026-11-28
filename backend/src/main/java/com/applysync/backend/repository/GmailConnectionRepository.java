
package com.applysync.backend.repository;

import com.applysync.backend.model.GmailConnection;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface GmailConnectionRepository
        extends MongoRepository<GmailConnection, String> {

    Optional<GmailConnection> findByUserId(String userId);

    void deleteByUserId(String userId);
}
