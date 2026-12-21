/*
 * Copyright (c) 2024 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 29/8/2024
 */

package aragones.sergio.readercollection.presentation.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

internal val EbonyClay = Color(0xFF2C2C42) // should be 0xFF2C2C42
internal val Dolphin = Color(0xFF656583) // should be 0x752C2C42
internal val White = Color(0xFFFFFFFF)
internal val Alto = Color(0xFFCECECE)
internal val RoseBud = Color(0xFFF9B197) // should be 0xFFFBB2A3
internal val LightRoseBud = Color(0x75F9B197) // should be 0x75FBB2A3
internal val PaleSlate = Color(0xFFCECDCE) // should be 0xFFC3BFC1
internal val Boulder = Color(0xFF757575) // should be 0xFF7A7A7A
internal val Red = Color(0xFFEE0000) // should be 0xFF7A7A7A
internal val AthensGray = Color(0xFFF7F8F9)
internal val GunPowder = Color(0xFF3D3D5C)
internal val Tide = Color(0xFFBDB5AE)
internal val Shamrock = Color(0xFF4ADE80)
internal val Jewel = Color(0xFF15803D)

@Composable
fun ColorScheme.isLight() = this.background.luminance() > 0.5

val ColorScheme.selector: Color
    @Composable get() = if (isLight()) PaleSlate else Boulder

val ColorScheme.success: Color
    @Composable get() = if (isLight()) Jewel else Shamrock