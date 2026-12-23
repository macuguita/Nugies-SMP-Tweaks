package com.macuguita.poppy_smp_tweaks

import com.macuguita.assembler_core.api.config.ConfigComment

class PoppySMPTweaksConfig {
    @ConfigComment("Whether the end portal is enabled")
    var isEndEnabled: Boolean = false
    @ConfigComment("Whether the nether portal is enabled")
    var isNetherEnabled: Boolean = false
}