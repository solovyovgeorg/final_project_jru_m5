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
    @Query(value = """
    SELECT *
    FROM deadlines
    WHERE deadline <= :now
    AND status NOT in ('ARCHIVED','EXPIRED')
    """, nativeQuery = true)
    List<DeadlineEntity> findExpired(@Param("now") Timestamp now);

}
