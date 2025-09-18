package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.math.Vector3;
import icu.lyt0628.qs.model.PlayerState;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.data.mongodb.repository.Update;
import reactor.core.publisher.Mono;


public interface PlayerStateRepo
extends ReactiveMongoRepository<PlayerState, String> {
//    Mono<PlayerState> findByUid(String uid);

//    @Query("{ 'uid': ?0 }")
//    @Update("{ '$set': { 'pos': ?1 } }")
//    Mono<Long> updatePositionByUid(String uid, Vector3 pos);
}
