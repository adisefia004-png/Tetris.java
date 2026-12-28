import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;
import javax.microedition.media.*;
import java.util.*;
public class Tetris extends MIDlet {
public void startApp(){Display.getDisplay(this).setCurrent(new Game());}
public void pauseApp(){}
public void destroyApp(boolean b){}
class Game extends Canvas implements Runnable {
int state=0,menu=0,musikOn=1,skor=0,level=1;
int[][] papan=new int[20][10];
int[][] bentuk={
{0x0F00,0x2222,0x00F0,0x4444},
{0xCC00,0xCC00,0xCC00,0xCC00},
{0x0E40,0x4C40,0x4E00,0x4640},
{0x06C0,0x8C40,0x6C00,0x4620},
{0x0C60,0x4C80,0xC600,0x2640},
{0x08E0,0x6440,0x0E20,0x44C0},
{0x02E0,0x4460,0x0E80,0xC440}};
int[] warna={0x00FFFF,0xFFFF00,0xFF00FF,0x00FF00,0xFF0000,0x0000FF,0xFF8800};
int jenis=0,putar=0,cx=3,cy=0,timer=0;
Random r=new Random();
int[] lagu={76,71,72,74,72,71,69,69,72,76,74,72,71,71,72,74,76,72,69,69,69,0,74,77,72,69,69,69,0,72,74,76,72,69,69,72,76,74,72,71,71,72,74,76,72,69,69};
int[] dur={2,1,1,2,1,1,2,1,1,2,1,1,2,1,1,2,2,2,2,1,1,1,1,2,1,1,2,1,1,1,1,2,1,1,2,1,1,2,1,1,2,1,1,2,2,2,2,1};
Game(){
new Thread(this).start();
new Thread(){public void run(){
while(true){
if(musikOn==1){
for(int i=0;i<lagu.length;i++){
if(musikOn==0)break;
try{if(lagu[i]>0)Manager.playTone(lagu[i],dur[i]*150,80);else Thread.sleep(dur[i]*150);}catch(Exception e){}
try{Thread.sleep(20);}catch(Exception e){}
}
}else{try{Thread.sleep(200);}catch(Exception e){}}
}}.start();
baru();
}
void baru(){jenis=r.nextInt(7);putar=0;cx=3;cy=0;if(!bisa(cx,cy,putar)){state=4;}}
boolean bisa(int x,int y,int p){
for(int i=0;i<16;i++)if((bentuk[jenis][p]>>(15-i)&1)==1){
int bx=x+i%4,by=y+i/4;
if(bx<0||bx>=10||by>=20)return false;
if(by>=0&&papan[by][bx]!=0)return false;}
return true;}
void kunci(){
for(int i=0;i<16;i++)if((bentuk[jenis][putar]>>(15-i)&1)==1){
int bx=cx+i%4,by=cy+i/4;
if(by>=0)papan[by][bx]=jenis+1;}
int hapus=0;
for(int y=19;y>=0;y--){boolean penuh=true;
for(int x=0;x<10;x++)if(papan[y][x]==0)penuh=false;
if(penuh){hapus++;
for(int yy=y;yy>0;yy--)for(int x=0;x<10;x++)papan[yy][x]=papan[yy-1][x];
for(int x=0;x<10;x++)papan[0][x]=0;y++;}}
skor+=hapus*100;if(skor>level*500)level++;
baru();}
public void run(){while(true){
if(state==3){timer++;if(timer>25-level*2){timer=0;if(bisa(cx,cy+1,putar))cy++;else kunci();}}
repaint();try{Thread.sleep(30);}catch(Exception e){}}}
protected void keyPressed(int k){int a=getGameAction(k);
if(state==0){state=1;return;}
if(state==1){
if(a==UP)menu=(menu+2)%3;
if(a==DOWN)menu=(menu+1)%3;
if(k==KEY_NUM5){musikOn=1-musikOn;return;}
if(a==FIRE){
if(menu==0){for(int y=0;y<20;y++)for(int x=0;x<10;x++)papan[y][x]=0;skor=0;level=1;state=3;baru();}
else if(menu==1)state=2;
else if(menu==2)notifyDestroyed();
}
return;}
if(state==2){if(a==FIRE)state=1;return;}
if(state==4){if(a==FIRE)state=1;return;}
if(state==3){
if(a==LEFT&&bisa(cx-1,cy,putar))cx--;
if(a==RIGHT&&bisa(cx+1,cy,putar))cx++;
if(a==DOWN&&bisa(cx,cy+1,putar))cy++;
if(a==UP){int p=(putar+1)%4;if(bisa(cx,cy,p))putar=p;}
if(k==KEY_NUM5){while(bisa(cx,cy+1,putar))cy++;kunci();}
if(k==KEY_NUM0){musikOn=1-musikOn;}
}}
void blok(Graphics g,int x,int y,int c){
g.setColor(warna[c]);g.fillRect(x,y,12,12);
g.setColor(255,255,255);g.fillRect(x,y,12,2);g.fillRect(x,y,2,12);
g.setColor(0,0,0);g.drawRect(x,y,12,12);}
protected void paint(Graphics g){
g.setColor(0,0,40);g.fillRect(0,0,240,320);
g.setColor(255,255,255);
if(state==0){
g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_BOLD,Font.SIZE_LARGE));
g.drawString("TETRIS",85,100,0);
g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_PLAIN,Font.SIZE_MEDIUM));
g.drawString("Tekan tombol apa saja",50,150,0);
for(int i=0;i<7;i++)blok(g,20+i*28,200,i);
}else if(state==1){
g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_BOLD,Font.SIZE_LARGE));
g.drawString("MAIN MENU",60,60,0);
String[] m={"Mulai Main","Cara Main","Keluar"};
for(int i=0;i<3;i++){
if(menu==i)g.drawString("> "+m[i],60,120+i*30,0);
else g.drawString("  "+m[i],60,120+i*30,0);}
g.drawString("Musik: "+(musikOn==1?"ON":"OFF")+" (tombol 5)",30,230,0);
}else if(state==2){
g.drawString("CARA MAIN:",40,60,0);
g.drawString("4/6 = Geser",40,100,0);
g.drawString("Atas = Putar",40,130,0);
g.drawString("5 = Jatuh cepat",40,160,0);
g.drawString("0 = Musik ON/OFF",40,190,0);
g.drawString("Tekan 5 kembali",40,240,0);
}else if(state==4){
g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_BOLD,Font.SIZE_LARGE));
g.drawString("GAME OVER",55,100,0);
g.drawString("Skor: "+skor,70,150,0);
g.drawString("Tekan 5 ke Menu",40,200,0);
}else{
g.setColor(255,255,255);g.drawRect(40,10,122,242);
for(int y=0;y<20;y++)for(int x=0;x<10;x++)if(papan[y][x]!=0)blok(g,41+x*12,11+y*12,papan[y][x]-1);
for(int i=0;i<16;i++)if((bentuk[jenis][putar]>>(15-i)&1)==1)blok(g,41+(cx+i%4)*12,11+(cy+i/4)*12,jenis);
g.setColor(255,255,255);
g.drawString("SKOR",175,30,0);g.drawString(""+skor,175,50,0);
g.drawString("LEVEL",175,90,0);g.drawString(""+level,175,110,0);
g.drawString("0=Musik",175,160,0);
}
}
}
}import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;
import javax.microedition.media.*;
import java.util.*;
public class Tetris extends MIDlet {
public void startApp(){Display.getDisplay(this).setCurrent(new Game());}
public void pauseApp(){}
public void destroyApp(boolean b){}
class Game extends Canvas implements Runnable {
int state=0,menu=0,musikOn=1,skor=0,level=1;
int[][] papan=new int[20][10];
int[][] bentuk={
{0x0F00,0x2222,0x00F0,0x4444},
{0xCC00,0xCC00,0xCC00,0xCC00},
{0x0E40,0x4C40,0x4E00,0x4640},
{0x06C0,0x8C40,0x6C00,0x4620},
{0x0C60,0x4C80,0xC600,0x2640},
{0x08E0,0x6440,0x0E20,0x44C0},
{0x02E0,0x4460,0x0E80,0xC440}};
int[] warna={0x00FFFF,0xFFFF00,0xFF00FF,0x00FF00,0xFF0000,0x0000FF,0xFF8800};
int jenis=0,putar=0,cx=3,cy=0,timer=0;
Random r=new Random();
int[] lagu={76,71,72,74,72,71,69,69,72,76,74,72,71,71,72,74,76,72,69,69,69,0,74,77,72,69,69,69,0,72,74,76,72,69,69,72,76,74,72,71,71,72,74,76,72,69,69};
int[] dur={2,1,1,2,1,1,2,1,1,2,1,1,2,1,1,2,2,2,2,1,1,1,1,2,1,1,2,1,1,1,1,2,1,1,2,1,1,2,1,1,2,1,1,2,2,2,2,1};
Game(){
new Thread(this).start();
new Thread(){public void run(){
while(true){
if(musikOn==1){
for(int i=0;i<lagu.length;i++){
if(musikOn==0)break;
try{if(lagu[i]>0)Manager.playTone(lagu[i],dur[i]*150,80);else Thread.sleep(dur[i]*150);}catch(Exception e){}
try{Thread.sleep(20);}catch(Exception e){}
}
}else{try{Thread.sleep(200);}catch(Exception e){}}
}}.start();
baru();
}
void baru(){jenis=r.nextInt(7);putar=0;cx=3;cy=0;if(!bisa(cx,cy,putar)){state=4;}}
boolean bisa(int x,int y,int p){
for(int i=0;i<16;i++)if((bentuk[jenis][p]>>(15-i)&1)==1){
int bx=x+i%4,by=y+i/4;
if(bx<0||bx>=10||by>=20)return false;
if(by>=0&&papan[by][bx]!=0)return false;}
return true;}
void kunci(){
for(int i=0;i<16;i++)if((bentuk[jenis][putar]>>(15-i)&1)==1){
int bx=cx+i%4,by=cy+i/4;
if(by>=0)papan[by][bx]=jenis+1;}
int hapus=0;
for(int y=19;y>=0;y--){boolean penuh=true;
for(int x=0;x<10;x++)if(papan[y][x]==0)penuh=false;
if(penuh){hapus++;
for(int yy=y;yy>0;yy--)for(int x=0;x<10;x++)papan[yy][x]=papan[yy-1][x];
for(int x=0;x<10;x++)papan[0][x]=0;y++;}}
skor+=hapus*100;if(skor>level*500)level++;
baru();}
public void run(){while(true){
if(state==3){timer++;if(timer>25-level*2){timer=0;if(bisa(cx,cy+1,putar))cy++;else kunci();}}
repaint();try{Thread.sleep(30);}catch(Exception e){}}}
protected void keyPressed(int k){int a=getGameAction(k);
if(state==0){state=1;return;}
if(state==1){
if(a==UP)menu=(menu+2)%3;
if(a==DOWN)menu=(menu+1)%3;
if(k==KEY_NUM5){musikOn=1-musikOn;return;}
if(a==FIRE){
if(menu==0){for(int y=0;y<20;y++)for(int x=0;x<10;x++)papan[y][x]=0;skor=0;level=1;state=3;baru();}
else if(menu==1)state=2;
else if(menu==2)notifyDestroyed();
}
return;}
if(state==2){if(a==FIRE)state=1;return;}
if(state==4){if(a==FIRE)state=1;return;}
if(state==3){
if(a==LEFT&&bisa(cx-1,cy,putar))cx--;
if(a==RIGHT&&bisa(cx+1,cy,putar))cx++;
if(a==DOWN&&bisa(cx,cy+1,putar))cy++;
if(a==UP){int p=(putar+1)%4;if(bisa(cx,cy,p))putar=p;}
if(k==KEY_NUM5){while(bisa(cx,cy+1,putar))cy++;kunci();}
if(k==KEY_NUM0){musikOn=1-musikOn;}
}}
void blok(Graphics g,int x,int y,int c){
g.setColor(warna[c]);g.fillRect(x,y,12,12);
g.setColor(255,255,255);g.fillRect(x,y,12,2);g.fillRect(x,y,2,12);
g.setColor(0,0,0);g.drawRect(x,y,12,12);}
protected void paint(Graphics g){
g.setColor(0,0,40);g.fillRect(0,0,240,320);
g.setColor(255,255,255);
if(state==0){
g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_BOLD,Font.SIZE_LARGE));
g.drawString("TETRIS",85,100,0);
g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_PLAIN,Font.SIZE_MEDIUM));
g.drawString("Tekan tombol apa saja",50,150,0);
for(int i=0;i<7;i++)blok(g,20+i*28,200,i);
}else if(state==1){
g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_BOLD,Font.SIZE_LARGE));
g.drawString("MAIN MENU",60,60,0);
String[] m={"Mulai Main","Cara Main","Keluar"};
for(int i=0;i<3;i++){
if(menu==i)g.drawString("> "+m[i],60,120+i*30,0);
else g.drawString("  "+m[i],60,120+i*30,0);}
g.drawString("Musik: "+(musikOn==1?"ON":"OFF")+" (tombol 5)",30,230,0);
}else if(state==2){
g.drawString("CARA MAIN:",40,60,0);
g.drawString("4/6 = Geser",40,100,0);
g.drawString("Atas = Putar",40,130,0);
g.drawString("5 = Jatuh cepat",40,160,0);
g.drawString("0 = Musik ON/OFF",40,190,0);
g.drawString("Tekan 5 kembali",40,240,0);
}else if(state==4){
g.setFont(Font.getFont(Font.FACE_SYSTEM,Font.STYLE_BOLD,Font.SIZE_LARGE));
g.drawString("GAME OVER",55,100,0);
g.drawString("Skor: "+skor,70,150,0);
g.drawString("Tekan 5 ke Menu",40,200,0);
}else{
g.setColor(255,255,255);g.drawRect(40,10,122,242);
for(int y=0;y<20;y++)for(int x=0;x<10;x++)if(papan[y][x]!=0)blok(g,41+x*12,11+y*12,papan[y][x]-1);
for(int i=0;i<16;i++)if((bentuk[jenis][putar]>>(15-i)&1)==1)blok(g,41+(cx+i%4)*12,11+(cy+i/4)*12,jenis);
g.setColor(255,255,255);
g.drawString("SKOR",175,30,0);g.drawString(""+skor,175,50,0);
g.drawString("LEVEL",175,90,0);g.drawString(""+level,175,110,0);
g.drawString("0=Musik",175,160,0);
}
}
}
}
