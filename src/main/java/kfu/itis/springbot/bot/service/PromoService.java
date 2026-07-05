package kfu.itis.springbot.bot.service;

import kfu.itis.springbot.bot.model.Promocode;
import kfu.itis.springbot.bot.model.repo.PromoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class PromoService {


    private final PromoRepository promocodeRepository;

    public PromoService(PromoRepository promocodeRepository) {
        this.promocodeRepository = promocodeRepository;
    }

    @Transactional
    public String getAndActivatePromocode() {
        Optional<Promocode> promo = promocodeRepository.findRandomUnsedPromo();

        if (promo.isPresent()) {
            Promocode promocode = promo.get();
            promocode.setIsActivated(true);
            promocodeRepository.save(promocode);

            return promocode.getCode();
        }

        return null;
    }
}
