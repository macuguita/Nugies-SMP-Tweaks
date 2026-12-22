package com.macuguita.poppy_smp_tweaks

import folk.sisby.kaleido.api.WrappedConfig
import folk.sisby.kaleido.lib.quiltconfig.api.annotations.Comment

class PoppySMPTweaksConfig : WrappedConfig() {
    @Comment("Whether the end portal is enabled")
    var isEndEnabled: Boolean = false
    @Comment("Whether the nether portal is enabled")
    var isNetherEnabled: Boolean = false
}