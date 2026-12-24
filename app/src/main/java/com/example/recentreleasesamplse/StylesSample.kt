/*
@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.example.recentreleasesamplse

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.style.CommonStyle
import androidx.compose.foundation.style.CommonStyleScope
import androidx.compose.foundation.style.CustomStyle
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.Fill
import androidx.compose.foundation.style.StyleResolver
import androidx.compose.foundation.style.animate
import androidx.compose.foundation.style.appearance
import androidx.compose.foundation.style.pressed
import androidx.compose.foundation.style.rememberUpdatedStyleState
import androidx.compose.foundation.style.styleLocalOf
import androidx.compose.foundation.style.stylePropertyOf
import androidx.compose.foundation.style.styleResolver
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp


// name is for Debuggin
*/
/*
**The Nuance: There is now an added string parameter ("CardFill").
* This is used for debugging and diagnostics—if we open the Layout Inspector at runtime,
* these names will explicitly show up next to their values instead of showing up as raw, untyped memory addresses. The trailing lambdas ({ 0f } and { Color.Transparent }) are the default fallback values if a component is rendered without any style.
 *//*

val CardFill = stylePropertyOf<Fill>("CardFill") { Fill.None }
val CardRadius = stylePropertyOf<Float>("CardRadius") { 16f }
val CardTextColor = stylePropertyOf<Color>("CardTextColor") { Color.Black }

val ButtonFill = stylePropertyOf<Fill>("ButtonFill") { Fill.None }
val ButtonRadius = stylePropertyOf<Float>("ButtonRadius") { 12f }
val ButtonTextColor = stylePropertyOf<Color>("ButtonTextColor") { Color.White }

val DialogFill = stylePropertyOf<Fill>("DialogFill") { Fill.None }
val DialogTitleColor = stylePropertyOf<Color>("DialogTitleColor") { Color.Black }

// Global contextual defaults
val LocalDefaultTextColor = styleLocalOf<Color>("dtc") { Color.DarkGray }
val LocalDefaultPadding = styleLocalOf<Dp>("dp") { 12.dp } // inside style DSL as primitives

val DefaultCardStyle: CommonStyle = CommonStyle {
    CardFill.provide(Fill(Color.White))
    CardRadius.provide(16f)
    CardTextColor.provide(Color.Black)
}

val DefaultButtonStyle: CommonStyle = CommonStyle {
    ButtonFill.provide(Fill(Color(0xFF6200EE)))
    ButtonRadius.provide(12f)
    ButtonTextColor.provide(Color.White)
}

val DefaultDialogStyle: CommonStyle = CommonStyle {
    DialogFill.provide(Fill(Color(0xFFF5F5F5)))
    DialogTitleColor.provide(Color(0xFF1C1B1F))
}

data class AppTheme(
    val card: CommonStyle = DefaultCardStyle,
    val button: CommonStyle = DefaultButtonStyle,
    val dialog: CommonStyle = DefaultDialogStyle
)

val DefaultTheme = AppTheme()

@Composable
fun CardView(
    title: String,
    theme: AppTheme = DefaultTheme,
    modifier: Modifier = Modifier
) {
    val resolver = remember(theme.card) { StyleResolver(theme.card) }

    Box(
        modifier = modifier
            .styleResolver(resolver)
            .appearance {
                background = resolver.resolve { CardFill.value }
            }
    ) {
        Text(
            text = title,
            color = Color.Black,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
fun ButtonView(
    label: String,
    theme: AppTheme = DefaultTheme,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val resolver = remember(theme.button) { StyleResolver(theme.button) }

    Button(
        onClick = onClick,
        modifier = modifier
            .styleResolver(resolver)
            .appearance {
                // todo bad - directly accessing raw values
                background = resolver.resolve { ButtonFill.value }
            }
    ) {
        Text(
            text = label,
            color = Color.White
        )
    }
}

@Composable
fun DialogView(
    title: String,
    theme: AppTheme = DefaultTheme,
    modifier: Modifier = Modifier
) {
    val resolver = remember(theme.dialog) { StyleResolver(theme.dialog) }

    Surface(
        modifier = modifier
            .styleResolver(resolver)
            .appearance {
                background = resolver.resolve { DialogFill.value }
            }
    ) {
        Text(
            text = title,
            color = Color.Black,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, device = "id:pixel_5")
@Composable
fun DemoScreen() {
    val theme = DefaultTheme

    MaterialTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            CardView(title = "Card example", theme = theme)
            ButtonView(label = "Click me", theme = theme)
            DialogView(title = "Dialog example", theme = theme)
        }
    }
}

val LocalNeonCornerRadius = stylePropertyOf("Neon Corner Radius") { 4.dp }
val LocalNeonGlowColor = stylePropertyOf("Neon Glow Color") { Color(0xFF00F0FF) }


@OptIn(ExperimentalFoundationStyleApi::class)
interface NeonBrandStyleScope : CommonStyleScope {
    // Expose standard geometry
    fun cornerRadius(radius: Dp): Unit = LocalNeonCornerRadius.provide(radius)

    // Expose custom brand effect
    fun neonGlow(color: Color): Unit = LocalNeonGlowColor.provide(color)

    // Add contentColor in the NeonBrandStyleScope
    fun contentColor(color: Color) = LocalNeonContentColor.provide(color)
}


fun NeonBrandStyleScope.neonBrand(
    color: Color,
    cornerRadius: Dp = 16.dp
) {
    neonGlow(color)
    cornerRadius(cornerRadius)
}


// TODO example

*/
/*
neonGlow(Color(0xFF00F0FF))
cornerRadius(16.dp)

They can now call our unified helper in a single line:
neonBrand(color = Color(0xFF00F0FF), cornerRadius = 16.dp)
*//*


fun interface NeonBrandStyle : CustomStyle<NeonBrandStyleScope> {
    companion object : NeonBrandStyle {
        override fun NeonBrandStyleScope.applyStyle() {}
    }
}

private fun NeonBrandStyle.toCommonStyle() = CommonStyle {
    val scope = object : NeonBrandStyleScope, CommonStyleScope by this {}
    with(scope) { applyStyle() }
}


// TODO
*/
/*
toCommonStyle() is the translation layer. Because the engine is unopinionated,
it doesn't understand NeonBrandStyle. It only knows CommonStyle.
*//*



fun Modifier.acmeNeonGlow(styleResolver: StyleResolver): Modifier = this.drawBehind {
    styleResolver.resolve {
        val glowColor = LocalNeonGlowColor.value
        val corner = LocalNeonCornerRadius.value.toPx()

        // Define custom glow
        if (glowColor != Color.Transparent) {
            val glowRadius = maxOf(size.width, size.height) * 0.85f
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color.White.copy(alpha = 0.95f),
                    0.35f to glowColor,
                    0.75f to glowColor.copy(alpha = 0.35f),
                    1.0f to Color.Transparent,
                    radius = glowRadius, center = center
                ),
                radius = glowRadius, center = center
            )
        }

        // Define corner radius
        if (corner > 0f) {
            drawRoundRect(
                color = Color(0xFFFF007F),
                style = Stroke(width = 2.dp.toPx()),
                cornerRadius = CornerRadius(corner)
            )
        }
    }
}


@Composable
@Preview

fun GlowButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    style: NeonBrandStyle = NeonBrandStyle,
    content: @Composable () -> Unit = { CustomText("Glow Button") }
) {
    val mutableInteractionSource = remember { MutableInteractionSource() }
    val styleState = rememberUpdatedStyleState(mutableInteractionSource)
    val styleResolver = remember { StyleResolver(style.toCommonStyle(), styleState) }

    Box(
        modifier = modifier
            .styleResolver(styleResolver)
            .acmeNeonGlow(styleResolver)
            .clickable(
                true,
                interactionSource = mutableInteractionSource,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}


// TODO style based styling/anim
@Composable
fun StateBasedAnimation() {
    GlowButton(
        onClick = { */
/* Handle click *//*
 },
        style = NeonBrandStyle {
            // Base Idle Tokens
            neonGlow(Color(0xFF00F0FF))
            cornerRadius(20.dp)

            // Custom Press Transition
            pressed {
                animate {
                    neonGlow(Color(0xFFFFB800))
                    cornerRadius(4.dp)
                }
            }
        }
    )
}

// Add in Content Color as a parameter
val LocalNeonContentColor = styleLocalOf("Neon Content Color") { Color.White }


// Add Custom Text Composable
@Composable
fun CustomText(
    text: String,
    modifier: Modifier = Modifier,
    style: NeonBrandStyle = NeonBrandStyle,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    autoSize: TextAutoSize? = null,
) {
    // Maintain the local style resolver
    val styleResolver = remember(style) { StyleResolver(style.toCommonStyle()) }

    BasicText(
        text = text,
        // Attach this node into the StyleResolver hierarchy for parent tree lookups
        modifier = modifier.styleResolver(styleResolver),
        onTextLayout = onTextLayout,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        // ColorProducer callback: Resolves inherited color during the Draw phase.
        color = {
            styleResolver.resolve {
                LocalNeonContentColor.value
            }
        },
        autoSize = autoSize,
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun InheritanceDemo() {
    Box(modifier = Modifier) {
        GlowButton(
            style = NeonBrandStyle {
                neonGlow(Color(0xFF00F0FF))
                cornerRadius(16.dp)

                // Parent provides inherited color to all children
                contentColor(Color.Black)

                // State animation automatically propagates down the tree
                pressed {
                    animate {
                        neonGlow(Color(0xFFFF007F))
                        cornerRadius(4.dp)
                        contentColor(Color(0xFFFF007F))
                    }
                }
            }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Inherits text color
                CustomText("Inherited")

                // Inherits text color
                CustomText("Also inherited")

                // Overridden - will need to override the
                CustomText(
                    text = "Override color",
                    style = NeonBrandStyle { contentColor(Color.Yellow) }
                )
            }
        }
    }
}



*/
