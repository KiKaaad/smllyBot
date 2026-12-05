package com.kika.smllybot.modules.tops.Global;

import com.kika.database.sql.user.bank.dto.BankTopAmount;

import java.util.List;

public record GlobalTopContext(
        List<BankTopAmount> bank,
        String value,
        long owner
) {}
