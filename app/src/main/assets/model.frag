precision mediump float;
uniform vec3 renk;
uniform sampler2D doku;
uniform bool dokulu;
varying vec3 yon;
varying vec2 uv;
void main() {
    vec3 malzeme = renk;
    if (dokulu) {
        vec4 ornek = texture2D(doku, uv);
        // Ağ biçimli antenlerin saydam aralıklarından arkası görünsün.
        if (ornek.a < 0.27) discard;
        malzeme *= ornek.rgb;
    }
    vec3 n = normalize(yon);
    if (!gl_FrontFacing) n = -n;
    vec3 isik = normalize(vec3(-0.48, 0.68, 0.78));
    float gunes = max(dot(n, isik), 0.0);
    float yansima = max(dot(n, normalize(vec3(0.7, -0.6, 0.25))), 0.0);
    vec3 ton = vec3(0.34, 0.38, 0.45) + vec3(0.93, 0.9, 0.82) * gunes
        + vec3(0.14, 0.22, 0.39) * yansima;
    gl_FragColor = vec4(malzeme * ton, 1.0);
}
