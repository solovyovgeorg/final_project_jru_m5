package com.example.deadliner.repository;

import com.example.deadliner.model.DeadlineEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.sql.Timestamp;
import java.util.List;

@Repository
public interface DeadlineEntityRepositiory extends CrudRepository<DeadlineEntity, Long> {
    @Query("SELECT d FROM DeadlineEntity d WHERE d.deadline <= :now")
    List<DeadlineEntity> findExpired(@Param("now") Timestamp now);
}
