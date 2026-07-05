package kfu.itis.springbot.bot.model.repo;

import kfu.itis.springbot.bot.model.Promocode;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;

import java.util.Optional;

public interface PromoRepository extends ListCrudRepository<Promocode, Long> {
    @Query("SELECT * FROM promocode WHERE is_activated = false ORDER BY RANDOM() LIMIT 1 FOR UPDATE")
    Optional<Promocode> findRandomUnsedPromo();
}
