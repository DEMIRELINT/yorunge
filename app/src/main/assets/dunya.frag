precision highp float;

uniform vec2 boyut;
uniform float yaricap;
uniform float boylam;
uniform vec2 enlem;  // sinüs ve kosinüs
uniform sampler2D yuzey;
uniform sampler2D bulut;
uniform sampler2D gece;

vec3 uzay(vec2 piksel) {
    vec2 hucre = floor(piksel / 31.0);
    float tohum = dot(hucre, vec2(12.9898, 78.233));
    vec3 sayi = fract(sin(tohum + vec3(0.0, 2.3, 5.1)) * 43758.54);
    vec2 yer = 3.0 + 25.0 * sayi.xy;
    float uzaklik = length(mod(piksel, 31.0) - yer);
    float parlaklik = pow(sayi.z, 4.0);
    float yildiz = (1.0 - smoothstep(0.0, 0.8 + 1.6 * parlaklik, uzaklik)) * parlaklik;
    return vec3(0.024, 0.075, 0.137) + yildiz * vec3(0.76, 0.87, 1.0);
}

void main() {
    // Görüş ışınının birim küreyle kesiştiği ön yüz, x² + y² + z² = 1.
    vec2 p = (gl_FragCoord.xy - 0.5 * boyut) / yaricap;
    float r = length(p);
    vec3 isik = normalize(vec3(-0.57, 0.49, 0.73));
    if (r > 1.0) {
        float hale = exp(-42.0 * (r - 1.0)) * clamp(0.53 + dot(p, isik.xy), 0.13, 1.0);
        gl_FragColor = vec4(uzay(gl_FragCoord.xy) + hale * vec3(0.12, 0.49, 0.91), 1.0);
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
    vec3 renk = kara * vec3(1.04, 1.26, 1.14) + vec3(0.008, 0.085, 0.116);
    renk = mix(renk, vec3(0.96, 0.98, 1.0), 0.98 * pow(yogunluk, 1.18));
    renk *= 0.13 + 0.92 * sqrt(max(0.0, aydinlik));
    renk += (1.0 - gunduz) * sehir * 0.85;
    float kenar = pow(1.0 - n.z, 3.0);
    renk += vec3(0.21, 0.55, 0.96) * kenar * (0.36 + gunduz);
    gl_FragColor = vec4(renk, 1.0);
}
