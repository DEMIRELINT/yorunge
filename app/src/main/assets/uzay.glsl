precision highp float;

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
