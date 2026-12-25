package com.pl.premier_zone.Player;

import org.hibernate.internal.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerRepository extends JpaRepository<Player,String>
{
    void deleteByName(String playerName);

    Optional<Player> findByName(String name);

}
