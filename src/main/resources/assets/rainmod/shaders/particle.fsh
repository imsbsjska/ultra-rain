#version 330 core
in vec4 vColor;
layout(location = 0) out vec4 fragColor;
void main() {
    if (vColor.a <= 0.0) discard;
    fragColor = vColor;
}
