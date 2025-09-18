package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.dialog.Dialog;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;


public interface DialogRepo extends ReactiveCrudRepository<Dialog, Long> {

        @Query("SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END FROM dialog d WHERE d.rid = :rid")
        Mono<Boolean> existsByRid(@Param("rid") String rid);

        @Query("SELECT * FROM dialog WHERE rid = :rid")
        Mono<Dialog> findByRid(@Param("rid") String rid);

        @Modifying
        @Query("UPDATE dialog SET root_node_id = :rootNodeId WHERE rid = :rid")
        Mono<Void> updateRootNodeIdByRid(@Param("rid") String rid, @Param("rotNodeId") String rootNodeId);
 }
