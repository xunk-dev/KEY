package com.spacekeyboard.keyboard

import androidx.compose.runtime.Composable

private const val INCOGNITO_SCALE = 0.58f

internal enum class PreviewKind(val description: Int) {
    SUG(R.string.preview_cd_sug),
    EMO(R.string.preview_cd_emo),
    APP(R.string.preview_cd_app),
    COPY(R.string.preview_cd_copy),
    OTP(R.string.preview_cd_otp),
    IMG(R.string.preview_cd_img),
    DSP(R.string.preview_cd_dsp),
    CAP(R.string.preview_cd_cap),
    SPELL(R.string.preview_cd_spell),
    CONV(R.string.preview_cd_conv),
    ASSIST(R.string.preview_cd_assist),
    GLIDE(R.string.preview_cd_glide),
    LANG(R.string.preview_cd_lang),
    REM(R.string.preview_cd_rem),
    ARZ(R.string.preview_cd_arz),
    HW(R.string.preview_cd_hw),
    VIB(R.string.preview_cd_vib),
    SND(R.string.preview_cd_snd),
    BUBBLE(R.string.preview_cd_bubble),
    SHAKE(R.string.preview_cd_shake),
    INCOG(R.string.preview_cd_incog),
    CLR(R.string.preview_cd_clr),
    DIC(R.string.preview_cd_dic),
    BAK(R.string.preview_cd_bak),
}

@Composable
internal fun SettingPreview(kind: PreviewKind) {
    val scale = if (kind == PreviewKind.INCOG) INCOGNITO_SCALE else PREVIEW_SCALE
    PreviewFrame(kind.description, scale) { PreviewArt(kind) }
}

@Composable
private fun PreviewArt(kind: PreviewKind) {
    when (kind) {
        PreviewKind.SUG -> SugArt()
        PreviewKind.EMO -> EmoArt()
        PreviewKind.APP -> AppArt()
        PreviewKind.COPY -> CopyArt()
        PreviewKind.OTP -> OtpArt()
        PreviewKind.IMG -> ImgArt()
        PreviewKind.DSP -> DspArt()
        PreviewKind.CAP -> CapArt()
        PreviewKind.SPELL -> SpellArt()
        PreviewKind.CONV -> ConvArt()
        PreviewKind.ASSIST -> AssistArt()
        PreviewKind.GLIDE -> GlideArt()
        PreviewKind.LANG -> LangArt()
        PreviewKind.REM -> RemArt()
        PreviewKind.ARZ -> ArzArt()
        PreviewKind.HW -> HwArt()
        PreviewKind.VIB -> VibArt()
        PreviewKind.SND -> SndArt()
        PreviewKind.BUBBLE -> BubbleArt()
        PreviewKind.SHAKE -> ShakeArt()
        PreviewKind.INCOG -> IncogArt()
        PreviewKind.CLR -> ClrArt()
        PreviewKind.DIC -> DicArt()
        PreviewKind.BAK -> BakArt()
    }
}
