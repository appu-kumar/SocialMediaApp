package org.appulearning.socialmediaapp.repository;

import org.appulearning.socialmediaapp.entity.Bot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BotRepository extends JpaRepository<Bot, Long> {}
