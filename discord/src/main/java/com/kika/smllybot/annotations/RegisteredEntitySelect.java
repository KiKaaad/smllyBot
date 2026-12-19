package com.kika.smllybot.annotations;

import net.dv8tion.jda.api.events.interaction.component.EntitySelectInteractionEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;

public record RegisteredEntitySelect(Object instance, Method method) {

    private static final Logger log = LoggerFactory.getLogger(RegisteredEntitySelect.class);

    public void invoke(EntitySelectInteractionEvent event, String[] args) {
        try {
            method.invoke(instance, event, args);
        } catch (Exception e) {
            log.error("❌ Возникла ошибка при регистрации энтити-селектора: ", e);
        }
    }

}
