uniform vec2 boyut;
uniform float yaricap;
uniform vec3 uydu; // Seçili modelin ekran merkezi ve piksel yarıçapı
uniform float boylam;
uniform vec2 enlem;  // sinüs ve kosinüs
uniform sampler2D yuzey;
uniform sampler2D bulut;
uniform sampler2D gece;

// Açık renkli bulutların üstünde de modelin dış hatları görünsün.
vec3 arkaPlan(vec3 renk) {
    if (uydu.z <= 0.0) return renk;
    float r = distance(gl_FragCoord.xy, uydu.xy) / uydu.z;
    return mix(vec3(0.024, 0.075, 0.137), renk, 0.12 + 0.88 * smoothstep(0.92, 1.1, r));
}

void main() {
    // Görüş ışınının birim küreyle kesiştiği ön yüz, x² + y² + z² = 1.
    vec2 p = (gl_FragCoord.xy - 0.5 * boyut) / yaricap;
    float r = length(p);
    vec3 isik = normalize(vec3(-0.57, 0.49, 0.73));
    if (r > 1.0) {
        float hale = exp(-42.0 * (r - 1.0)) * clamp(0.53 + dot(p, isik.xy), 0.13, 1.0);
        gl_FragColor = vec4(arkaPlan(uzay(gl_FragCoord.xy) + hale * vec3(0.12, 0.49, 0.91)), 1.0);
        return;
    }

    vec3 n = vec3(p, sqrt(max(0.0, 1.0 - r * r)));
    float y = enlem.y * n.y + enlem.x * n.z;
    float z = enlem.y * n.z - enlem.x * n.y;
    vec2 uv = vec2(0.5 + (atan(n.x, z) + boylam) / 6.2831853,
                   0.5 - asin(clamp(y, -1.0, 1.0)) / 3.14159265);
    vec3 kara = texture2D(yuzey, uv).rgb;
    float yogunluk = texture2D(bulut, uv).r;
    vec3 sehir = texture2D(gece, uv).rgb;

    // Sabit stüdyo ışığı ve bulutlar görsel amaçlıdır.
    float aydinlik = dot(n, isik);
    float gunduz = smoothstep(-0.13, 0.26, aydinlik);
    vec3 renk = kara * vec3(1.03, 1.08, 1.09) + vec3(0.003, 0.038, 0.062);
    renk = mix(renk, vec3(0.96, 0.98, 1.0), 0.94 * pow(yogunluk, 1.12));
    renk *= 0.13 + 0.92 * sqrt(max(0.0, aydinlik));
    renk += (1.0 - gunduz) * sehir * 0.85;
    float kenar = pow(1.0 - n.z, 3.0);
    renk += vec3(0.21, 0.55, 0.96) * kenar * (0.36 + gunduz);
    gl_FragColor = vec4(arkaPlan(renk), 1.0);
}
