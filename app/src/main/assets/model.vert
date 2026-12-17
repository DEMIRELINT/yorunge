uniform mat4 bakis;
uniform mat4 izdusum;
attribute vec3 nokta;
attribute vec3 normal;
attribute vec2 koordinat;
varying vec3 yon;
varying vec2 uv;

void main() {
    gl_Position = izdusum * bakis * vec4(nokta, 1.0);
    yon = mat3(bakis) * normal;
    uv = koordinat * 2.0;
}
