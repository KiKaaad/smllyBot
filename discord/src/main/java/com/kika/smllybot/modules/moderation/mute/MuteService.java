package com.kika.smllybot.modules.moderation.mute;

import com.kika.database.sql.guild.guild.MuteType;
import com.kika.database.sql.guild.guild.dto.GuildData;
import com.kika.database.sql.guild.mute.MuteTable;
import com.kika.database.sql.guild.mute.dto.MuteCreateData;
import com.kika.smllybot.handler.ErrorThrow;
import com.kika.smllybot.modules.moderation.TargetUser;
import com.kika.smllybot.modules.moderation.mute.ui.MuteUI;
import com.kika.smllybot.utils.CmdResponse;
import com.kika.smllybot.utils.Responser;
import com.kika.smllybot.utils.TimeUtil;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class MuteService {

    private final MuteTable muteTable;

    public MuteService(MuteTable muteTable) {
        this.muteTable = muteTable;
    }

    protected CmdResponse role(Guild guild, GuildData guildData, Member moderator, TargetUser targetUser) {
        long targetId = targetUser.getUser().getIdLong();
        String reason = targetUser.getReason();
        long moderatorId = moderator.getIdLong();
        Member targetMember = guild.getMemberById(targetId);
        Role muteRole = guild.getRoleById(guildData.getMuteRole());

        OffsetDateTime until = TimeUtil.calculateUntil(targetUser.getDuration(), targetUser.getUnit());
        if (until == null || until.isAfter(OffsetDateTime.now().plusDays(28)))
            return CmdResponse.error(ErrorThrow.timeoutOverhead());


        guild.addRoleToMember(targetMember, muteRole).queue();

        MuteCreateData data = new MuteCreateData(
                MuteType.ROLE,
                guild.getIdLong(),
                targetId,
                moderatorId,
                reason,
                until
        );
        muteTable.createMute(data);

        return CmdResponse.ok(List.of(MuteUI.mute(targetId, moderatorId, until, reason)));
    }

    protected CompletableFuture<CmdResponse> timeout(Guild guild, Member moderator, TargetUser targetUser) {
//        if (!moderator.canInteract(target)) {
//            log.error("❌ Вы не можете замутить этого пользователя: Роль пользователя выше вашей роли.");
//            return;
//        }

        OffsetDateTime until = TimeUtil.calculateUntil(targetUser.getDuration(), targetUser.getUnit());
        if (until == null || until.isAfter(OffsetDateTime.now().plusDays(28))) return CompletableFuture.completedFuture(
                CmdResponse.error(ErrorThrow.timeoutOverhead())
        );

        return guild.timeoutUntil(targetUser.getUser(), until).reason(targetUser.getReason()).submit().thenApply(
                success -> {
                    MuteCreateData data = new MuteCreateData(
                            MuteType.TIMEOUT,
                            guild.getIdLong(),
                            targetUser.getUser().getIdLong(),
                            moderator.getIdLong(),
                            targetUser.getReason(),
                            until
                    );
                    muteTable.createMute(data);

                    return CmdResponse.ok(List.of(MuteUI.mute(targetUser.getUser().getIdLong(), moderator.getIdLong(), until, targetUser.getReason())));
                }).exceptionally(error -> CmdResponse.error(ErrorThrow.undefined(error.getMessage())));
    }

    protected void unMute(MessageReceivedEvent event, Member target, Member moderator) {
        Guild guild = event.getGuild();

        if (!guild.getSelfMember().canInteract(target)) {
            Responser.sendTo15(event, ErrorThrow.smallPermission());
            return;
        }

//        if (!moderator.canInteract(target)) {
//            log.error("❌ Вы не можете замутить этого пользователя: Роль пользователя выше вашей роли.");
//            return;
//        }

        var response = MuteUI.unmute(target.getIdLong());

        muteTable.markAsUnmuted(target.getIdLong(), moderator.getIdLong(), target.getGuild().getIdLong());
        target.removeTimeout().queue();
        event.getChannel().sendMessageComponents(response).useComponentsV2(true).queue();
    }

}
