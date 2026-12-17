// Based on the velocity shaders of Natural Motion Blur by ItsPasi
// (https://github.com/ItsPasi/natural-motionblur-fabric), see LICENSE-MOTION-BLUR.
// velocityMode: 0 = before entities (first person), 1 = single pass (third person / riding),
//               2 = after the world (first person)
#version 330

uniform sampler2D MainSampler;
uniform sampler2D MainDepthSampler;

// Minecraft 1.21.6: the values live in one std140 uniform block.
// The order and types must match MotionBlurRenderer.java and motion_blur.json.
layout(std140) uniform MotionBlurUniforms {
    mat4 mvInverse;
    mat4 projInverse;
    mat4 prevModelView;
    mat4 prevProjection;
    vec3 cameraDelta;
    vec2 view_res;
    float blendFactor;
    int   sampleCount;
    int   blurProfile;
    int   velocityMode;
};

in vec2 texCoord;
layout(location = 0) out vec4 color;

vec3 reproject(vec3 screenPos) {
    vec3 ndc      = screenPos * 2.0 - 1.0;
    vec4 viewPos  = projInverse * vec4(ndc, 1.0);
    vec3 worldPos = (mvInverse * vec4(viewPos.xyz / viewPos.w, 1.0)).xyz + cameraDelta;
    vec4 prevClip = prevProjection * (prevModelView * vec4(worldPos, 1.0));
    return (prevClip.xyz / prevClip.w) * 0.5 + 0.5;
}

vec2 clampLength(vec2 velocity) {
    float lenSq = dot(velocity, velocity);
    return (lenSq > 0.16) ? velocity * (0.4 * inversesqrt(lenSq)) : velocity;
}

float noise(vec2 pos) {
    return fract(52.9829189 * fract(0.06711056 * pos.x + 0.00583715 * pos.y));
}

float blackmanSincWeight(float u) {
    float z = 1.89 * u;
    float sinc = abs(z) < 0.0001 ? 1.0 : sin(3.141592653589793 * z) / (3.141592653589793 * z);
    return sinc * (0.42 + 0.5 * cos(3.141592653589793 * u) + 0.08 * cos(6.28318530718 * u));
}

void main() {
    ivec2 texel = ivec2(gl_FragCoord.xy);
    float depth = texelFetch(MainDepthSampler, texel, 0).x;

    // Leave very close things (the hand) untouched.
    if (depth < 0.56) {
        color = texture(MainSampler, texCoord);
        return;
    }

    // Use the closest depth around this pixel to avoid blending edges badly.
    float dilatedDepth = depth;
    dilatedDepth = min(dilatedDepth, texelFetch(MainDepthSampler, texel + ivec2( 1,  0), 0).x);
    dilatedDepth = min(dilatedDepth, texelFetch(MainDepthSampler, texel + ivec2(-1,  0), 0).x);
    dilatedDepth = min(dilatedDepth, texelFetch(MainDepthSampler, texel + ivec2( 0,  1), 0).x);
    dilatedDepth = min(dilatedDepth, texelFetch(MainDepthSampler, texel + ivec2( 0, -1), 0).x);

    vec2 velFull = texCoord - reproject(vec3(texCoord, dilatedDepth)).xy;
    vec2 velocity;
    if (velocityMode == 1) {
        velocity = clampLength(velFull);
    } else {
        vec2 velCamera = texCoord - reproject(vec3(texCoord, 1.0)).xy;
        float camMag   = dot(velCamera, velCamera);
        if (camMag > 1e-12) {
            vec2 camPart = velCamera * (clamp(dot(velFull, velCamera), 0.0, camMag) / camMag);
            velocity = clampLength(velocityMode == 0 ? velFull - camPart : camPart);
        } else {
            velocity = clampLength(velocityMode == 0 ? velFull : vec2(0.0));
        }
    }

    // Blur shorter than half a pixel cannot be seen: skip the sampling loop.
    float lengthScale = blurProfile == 1 ? 3.4944 : 1.0;
    if (length(velocity * blendFactor * view_res) * lengthScale < 0.5) {
        color = texture(MainSampler, texCoord);
        return;
    }

    float speed = length(velocity);
    int baseSamples = clamp(int(ceil(speed * float(sampleCount))), 4, sampleCount);
    bool isWeighted = blurProfile == 1;
    int samples = isWeighted
        ? clamp(int(ceil(float(baseSamples) * 1.35)), 6, max(6, int(ceil(float(sampleCount) * 1.35))))
        : baseSamples;

    vec2 step = blendFactor * velocity * (isWeighted ? 3.64 * 0.96 : 1.0) / float(samples);
    float centerOffset = -float(samples) * 0.5;
    vec2 seed = texCoord * view_res;
    vec3 sum = vec3(0.0);
    float totalWeight = 0.0;

    for (int i = 0; i < samples; i++) {
        float fi = float(i);
        float jitter = noise(seed + vec2(fi, fi * 1.4));
        float offset = fi + centerOffset + jitter;
        vec2 pos = texCoord + offset * step;
        vec3 c = texture(MainSampler, pos).rgb;
        if (isWeighted) {
            float weight = blackmanSincWeight(offset * 2.0 / float(samples));
            sum += pow(max(c, vec3(0.0)), vec3(2.2)) * weight;
            totalWeight += weight;
        } else {
            sum += c * c;
            totalWeight += 1.0;
        }
    }

    if (totalWeight <= 0.0001) {
        color = texture(MainSampler, texCoord);
    } else if (isWeighted) {
        color = vec4(pow(clamp(sum / totalWeight, vec3(0.0), vec3(1.0)), vec3(1.0 / 2.2)), 1.0);
    } else {
        color = vec4(sqrt(sum / totalWeight), 1.0);
    }
}
