@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.example.recentreleasesamplse

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalFoundationStyleApi::class)
// 1. Define your design system tokens (draw + layout + inherited content)
private val backgroundColorProperty = stylePropertyOf("backgroundColor") { Color(0xFF6200EE) }
private val borderColorProperty = stylePropertyOf("borderColor") { Color.Transparent }
private val widthProperty = stylePropertyOf("width") { 160.dp }
private val heightProperty = stylePropertyOf("height") { 48.dp }
private val contentColorProperty = styleLocalOf("contentColor") { Color.White }

// 2. Define the strongly-typed scope
interface MyButtonStyleScope2 : CommonStyleScope {
    fun backgroundColor(color: Color) = backgroundColorProperty.provide(color)
    fun borderColor(color: Color) = borderColorProperty.provide(color)
    fun width(value: Dp) = widthProperty.provide(value)
    fun height(value: Dp) = heightProperty.provide(value)
    fun size(width: Dp, height: Dp) {
        width(width)
        height(height)
    }

    fun contentColor(color: Color) = contentColorProperty.provide(color)
}

// 3. Functional interface + bridge to CommonStyle
fun interface MyButtonStyle2 : CustomStyle<MyButtonStyleScope2> {
    companion object : MyButtonStyle2 {
        override fun MyButtonStyleScope2.applyStyle() {}
    }
}

internal fun MyButtonStyle2.toCommonStyle(): CommonStyle = CommonStyle {
    val scope = object : CommonStyleScope by this, MyButtonStyleScope2 {}
    with(scope) { applyStyle() }
}

// 4. Component wiring with both .placement and .appearance
@Suppress("DEPRECATION") // Needed until CommonStyleScope implements *StyleStateScope
@Composable
fun MyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: MyButtonStyle2 = MyButtonStyle2,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val styleState = rememberUpdatedStyleState(interactionSource) {
        // Use `it.isEnabled = enabled` on 1.14.0-alpha03
        // (or `it.isDisabled = !enabled` on newer 1.13.0-SNAPSHOT builds)
        it.isEnabled = enabled
    }
    val styleResolver = rememberStyleResolver(style.toCommonStyle(), styleState)

    Box(
        modifier = modifier
            .styleResolver(styleResolver)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                onClick = onClick,
            )
            .placement {
                styleResolver.resolve {
                    width = Breadth(widthProperty.value)
                    height = Breadth(heightProperty.value)
                }
            }
            .appearance {
                styleResolver.resolve {
                    background = Fill(backgroundColorProperty.value)
                    border = Fill(borderColorProperty.value)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

// 5. Usage with hovered, pressed, and disabled states animating both placement & appearance
@Composable
fun MyButtonDemo() {
    MyButton(
        onClick = {},
        style = MyButtonStyle2 {
            // Default / Idle
            size(width = 180.dp, height = 48.dp)
            backgroundColor(Color(0xFF6200EE))
            borderColor(Color.Transparent)
            contentColor(Color.White)

            hovered {
                animate {
                    backgroundColor(Color(0xFF7F39FB))
                    borderColor(Color(0xFFBB86FC))
                }
            }

            pressed {
                animate {
                    // Subtle shrink on press handled strictly in Layout phase
                    size(width = 172.dp, height = 44.dp)
                    backgroundColor(Color(0xFF3700B3))
                    borderColor(Color.White)
                }
            }

            disabled {
                backgroundColor(Color.LightGray)
                borderColor(Color.Gray)
                contentColor(Color.DarkGray)
            }
        },
    ) {
        // Child text can read `contentColorProperty.value` via its own styleResolver.resolve { ... }
        BasicText("Press Me")
    }
}
