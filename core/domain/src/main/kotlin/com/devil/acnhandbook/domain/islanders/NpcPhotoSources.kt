package com.devil.acnhandbook.domain.islanders

enum class NpcPhotoSource {
    HappyHomeParadise,
    BlathersRoost,
    NookLinkApp,
    ToyDayStockings,
    MayDay,
}

/**
 * In-game obtainable photo sources for every NPC.
 * An empty list indicates no obtainable framed photo exists for that NPC in ACNH.
 */
object NpcPhotoSources {
    private val hhp = listOf(NpcPhotoSource.HappyHomeParadise)

    val all: Map<String, List<NpcPhotoSource>> = mapOf(
        "npc-owl" to hhp,
        "npc-pge" to listOf(NpcPhotoSource.BlathersRoost, NpcPhotoSource.HappyHomeParadise),
        "npc-bey" to hhp,
        "npc-ows" to hhp,
        "npc-dnk" to emptyList(),
        "npc-alp" to hhp,
        "npc-boc" to hhp,
        "npc-tkkb" to hhp,
        "npc-mob" to hhp,
        "npc-mol" to hhp,
        "npc-chy" to hhp,
        "npc-tuk" to hhp,
        "npc-kpg" to hhp,
        "npc-gulb" to emptyList(),
        "npc-gul" to hhp,
        "npc-poo" to hhp,
        "npc-spn" to hhp,
        "npc-sza" to listOf(NpcPhotoSource.NookLinkApp, NpcPhotoSource.HappyHomeParadise),
        "npc-pkn" to hhp,
        "npc-rei" to listOf(NpcPhotoSource.ToyDayStockings, NpcPhotoSource.HappyHomeParadise),
        "npc-boa" to hhp,
        "npc-kpp" to hhp,
        "npc-bpt" to hhp,
        "npc-skk" to hhp,
        "npc-tkka" to hhp,
        "npc-hgc" to hhp,
        "npc-slo" to hhp,
        "npc-kps" to hhp,
        "npc-kpm" to hhp,
        "npc-hnw" to emptyList(),
        "npc-otg" to hhp,
        "npc-tap" to hhp,
        "npc-hgh" to hhp,
        "npc-chm" to hhp,
        "npc-mnc" to hhp,
        "npc-dod" to hhp,
        "npc-seo" to hhp,
        "npc-pck" to hhp,
        "npc-fox" to hhp,
        "npc-alw" to hhp,
        "npc-xct" to listOf(NpcPhotoSource.MayDay, NpcPhotoSource.HappyHomeParadise),
        "npc-hgs" to hhp,
        "npc-cml" to hhp,
        "npc-snw" to emptyList(),
        "npc-rcm" to emptyList(),
        "npc-rco" to listOf(NpcPhotoSource.NookLinkApp, NpcPhotoSource.HappyHomeParadise),
        "npc-rct" to emptyList(),
        "npc-ttla" to hhp,
        "npc-man" to hhp,
        "npc-doc" to hhp,
        "npc-gsta" to hhp,
        "npc-pyn" to hhp,
        // Legacy archive (amiibo-cameo)
        "npc-mka" to hhp,
        "npc-dgb" to hhp,
        "npc-bev" to hhp,
        "npc-dga" to hhp,
        "npc-szo" to hhp,
        "npc-upa" to hhp,
        "npc-grf" to hhp,
        "npc-lom" to hhp,
        "npc-ott" to hhp,
        "npc-plk" to hhp,
        "npc-plo" to hhp,
        "npc-fsl" to hhp,
        "npc-plm" to hhp,
        "npc-mnk" to hhp,
        "npc-wrl" to hhp,
        // Legacy archive (absent)
        "npc-hem" to emptyList(),
        "npc-liz" to emptyList(),
        "npc-mum" to emptyList(),
        "npc-gds" to emptyList(),
    )

    fun sourcesFor(id: String): List<NpcPhotoSource> = all[id].orEmpty()

    fun hasPhoto(id: String): Boolean = sourcesFor(id).isNotEmpty()
}
