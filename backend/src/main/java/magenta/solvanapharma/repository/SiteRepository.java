package magenta.solvanapharma.repository;

import magenta.solvanapharma.model.Site;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SiteRepository extends JpaRepository<Site, Long> {

    List<Site> findByRegionId(Long regionId);
}