package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.entity.Merchant;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface MerchantRepo extends ReactiveMongoRepository<Merchant, String> {
}
