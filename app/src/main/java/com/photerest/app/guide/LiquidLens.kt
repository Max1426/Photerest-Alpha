package com.photerest.app.guide
import com.photerest.app.R

import android.graphics.RuntimeShader
import androidx.annotation.RequiresApi
import androidx.compose.ui.geometry.Rect
internal fun interface LiquidLens {
    fun effect(width: Float, height: Float, padding: Float, radius: Float, displacement: Float, limits: Rect, topOnly: Boolean): android.graphics.RenderEffect
}

@RequiresApi(33)
internal fun newLiquidLens(): LiquidLens {
    val shader = RuntimeShader(
        """
        uniform shader source;
        uniform float2 bounds;
        uniform float topOnly;
        uniform float padding;
        uniform float radius;

        uniform float displacement;
        uniform float4 limits;

        half4 main(float2 p) {
            float size = min(bounds.x, bounds.y);
            float2 halfSize = bounds * 0.5;
            float2 center = float2(padding) + halfSize;
            float2 local = p - center;

            // Distance and normal of the rounded square. Smooth the interior diagonal
            // where competing flat sides would otherwise produce a direction seam.
            float cornerRadius = topOnly > 0.5 && local.y > 0.0 ? 0.0 : min(radius, size * 0.5);
            float2 q = abs(local) - (halfSize - cornerRadius);
            float2 corner = max(q, float2(0.0));
            float cornerLength = length(corner);
            float distance = cornerLength + min(max(q.x, q.y), 0.0) - cornerRadius;
            float blend = smoothstep(-size * 0.025, size * 0.025, q.x - q.y);
            float2 interiorNormal = normalize(float2(blend, 1.0 - blend));
            float2 cornerNormal = corner / max(cornerLength, 0.001);
            float2 normal = mix(interiorNormal, cornerNormal,
                smoothstep(0.0, size * 0.045, cornerLength)) * sign(local);

            // The sampling rate rises near the rim. A moving feature slows visually
            // as it crosses this region and moves at the normal rate in the center.
            float depth = max(-distance, 0.0);
            float bevel = 1.0 - smoothstep(0.0, min(size * 0.24, radius * 1.2), depth);
            float2 samplePoint = center + local * (1.0 - 0.11 * displacement / halfSize);
            // The two controls sit close to the dark column gutter. Use a lower
            // horizontal displacement to keep that gap from flooding the bevel.
            samplePoint += normal * min(float2(displacement * 0.48, displacement * 0.88),
                float2(size * 0.063, size * 0.31)) * bevel;
            half4 glass = source.eval(clamp(samplePoint, limits.xy, limits.zw));

            // A restrained directional glint is strongest on the upper and left rim.
            float light = dot(normal, float2(-0.54, -0.84));
            float rim = 1.0 - smoothstep(0.0, min(size * 0.042, radius * 0.12), depth);
            float glint = displacement > 0.0 ? rim * (0.045 + 0.31 * max(light, 0.0)) : 0.0;
            float shade = displacement > 0.0 ? rim * 0.16 * max(-light, 0.0) : 0.0;
            return half4(mix(glass.rgb * half(1.0 - shade), half3(glass.a), half(glint)), glass.a);
        }
        """.trimIndent()
    )
    // Validate RenderEffect creation before deciding which renderer the UI exposes.
    android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "source")
    return LiquidLens { width, height, padding, radius, displacement, limits, topOnly ->
        shader.setFloatUniform("bounds", width, height)
        shader.setFloatUniform("topOnly", if (topOnly) 1f else 0f)
        shader.setFloatUniform("padding", padding)
        shader.setFloatUniform("radius", radius)
        shader.setFloatUniform("displacement", displacement)
        shader.setFloatUniform("limits", limits.left, limits.top, limits.right, limits.bottom)
        android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "source")
    }
}
