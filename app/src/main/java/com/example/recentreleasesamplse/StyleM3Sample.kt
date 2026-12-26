@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.example.recentreleasesamplse


import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.style.Breadth
import androidx.compose.foundation.style.CommonStyle
import androidx.compose.foundation.style.CommonStyleScope
import androidx.compose.foundation.style.CustomStyle
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.Fill
import androidx.compose.foundation.style.animate
import androidx.compose.foundation.style.appearance
import androidx.compose.foundation.style.disabled
import androidx.compose.foundation.style.hovered
import androidx.compose.foundation.style.placement
import androidx.compose.foundation.style.pressed
import androidx.compose.foundation.style.rememberStyleResolver
import androidx.compose.foundation.style.rememberUpdatedStyleState
import androidx.compose.foundation.style.styleLocalOf
import androidx.compose.foundation.style.stylePropertyOf
import androidx.compose.foundation.style.styleResolver
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.recentreleasesamplse.ui.theme.RecentReleaseSamplseTheme

@OptIn(ExperimentalFoundationStyleApi::class)
// 1. Custom style tokens for our M3 Button enhancement
private val m3BorderColorProperty = stylePropertyOf("m3BorderColor") { Color.Transparent }
private val m3ScaleWidthProperty = stylePropertyOf("m3Width") { 180.dp }
private val m3ScaleHeightProperty = stylePropertyOf("m3Height") { 48.dp }

// 2. Typed DSL scope + CustomStyle interface
interface BrandedM3ButtonStyleScope : CommonStyleScope {
    fun borderColor(color: Color) = m3BorderColorProperty.provide(color)
    fun width(value: Dp) = m3ScaleWidthProperty.provide(value)
    fun height(value: Dp) = m3ScaleHeightProperty.provide(value)
}

fun interface BrandedM3ButtonStyle : CustomStyle<BrandedM3ButtonStyleScope> {
    companion object : BrandedM3ButtonStyle {
        override fun BrandedM3ButtonStyleScope.applyStyle() {}
    }
}

private fun BrandedM3ButtonStyle.toCommonStyle(): CommonStyle = CommonStyle {
    val scope = object : CommonStyleScope by this, BrandedM3ButtonStyleScope {}
    with(scope) { applyStyle() }
}

// 3. Wrap Material 3 Button and share the MutableInteractionSource
@Suppress("DEPRECATION") // Until CommonStyleScope implements *StyleStateScope
@Composable
fun BrandedM3Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: BrandedM3ButtonStyle = BrandedM3ButtonStyle,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    // Share ONE interactionSource between Material 3 Button and StyleState
    val interactionSource = remember { MutableInteractionSource() }
    val styleState = rememberUpdatedStyleState(interactionSource) {
        it.isEnabled = enabled // Use `it.isDisabled = !enabled` on newer 1.13-SNAPSHOT
    }
    val styleResolver = rememberStyleResolver(style.toCommonStyle(), styleState)

    androidx.compose.material3.Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .styleResolver(styleResolver)
            .placement {
                styleResolver.resolve {
                    width = Breadth(m3ScaleWidthProperty.value)
                    height = Breadth(m3ScaleHeightProperty.value)
                }
            }
            .appearance {
                styleResolver.resolve {
                    border = Fill(m3BorderColorProperty.value)
                }
            },
        content = content,
    )
}

// 4. App developer usage
@Composable
fun BrandedM3ButtonDemo() {
    BrandedM3Button(
        onClick = { /* Handle click */ },
        style = BrandedM3ButtonStyle {
            width(180.dp)
            height(48.dp)
            borderColor(Color.Transparent)

            hovered {
                animate {
                    borderColor(Color(0xFFBB86FC))
                }
            }
            pressed {
                animate {
                    width(172.dp)
                    height(44.dp)
                    borderColor(Color(0xFF00F0FF))
                }
            }
            disabled {
                borderColor(Color.Gray)
            }
        },
    ) {
        Text("Continue")
    }
}

// TODO : https://www.youtube.com/shorts/_LYYySmgyWk

@Preview
@Composable
private fun PrevBrandedButton() {
    RecentReleaseSamplseTheme {
        BrandedM3ButtonDemo()
    }
}