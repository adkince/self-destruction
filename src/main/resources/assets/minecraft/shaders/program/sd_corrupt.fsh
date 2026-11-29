#version 150
uniform sampler2D DiffuseSampler;
uniform float Mode;
out vec4 fragColor;
in vec2 texCoord;
void main(){
 vec2 uv=texCoord;
 if(Mode>3.5&&Mode<4.5)uv.y=1.0-uv.y;
 if(Mode>4.5&&Mode<5.5)uv.x=1.0-uv.x;
 if(Mode>5.5&&Mode<6.5)uv=floor(uv*vec2(160,90))/vec2(160,90);
 if(Mode>6.5&&Mode<7.5)uv.x+=sin(uv.y*34.0)*0.022;
 vec3 c=texture(DiffuseSampler,clamp(uv,0.0,1.0)).rgb;
 float l=dot(c,vec3(0.299,0.587,0.114));
 if(Mode>0.5&&Mode<1.5)c=vec3(l);
 if(Mode>1.5&&Mode<2.5)c=vec3(1.0)-c;
 if(Mode>2.5&&Mode<3.5)c=vec3(l*0.25,l,l*0.35);
 if(Mode>7.5&&Mode<8.5)c=vec3(texture(DiffuseSampler,clamp(uv+vec2(0.012,0),0.0,1.0)).r,c.g,texture(DiffuseSampler,clamp(uv-vec2(0.012,0),0.0,1.0)).b);
 if(Mode>8.5)c=floor(c*4.0)/4.0;
 fragColor=vec4(c,1.0);
}