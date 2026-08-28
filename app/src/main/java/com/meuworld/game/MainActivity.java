package com.meuworld.game;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    WorldView world;
    TextView info;
    String selected = "MOVER";

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(14, 22, 30));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(16, 8, 16, 8);
        top.setBackgroundColor(Color.rgb(19, 31, 43));

        TextView title = new TextView(this);
        title.setText("MEUWORLD");
        title.setTextColor(Color.rgb(255, 198, 42));
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        top.addView(title, new LinearLayout.LayoutParams(0, -2, 1));

        info = new TextView(this);
        info.setText("👥 0   🏠 0   👑 Reino Azul");
        info.setTextColor(Color.WHITE);
        info.setTextSize(13);
        top.addView(info);
        root.addView(top);

        world = new WorldView();
        root.addView(world, new LinearLayout.LayoutParams(-1, 0, 1));
        updateInfo();

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(16, 24, 31));

        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(8, 8, 8, 10);

        String[][] tools = {
            {"✋", "MOVER"}, {"🌳", "ÁRVORE"}, {"🏠", "CASA"},
            {"👤", "PESSOA"}, {"🔥", "FOGO"}, {"⚡", "RAIO"},
            {"☄️", "METEORO"}, {"⏸", "PAUSAR"}, {"⏩", "TEMPO"},
            {"💾", "SALVAR"}
        };

        for (String[] t : tools) {
            LinearLayout button = new LinearLayout(this);
            button.setOrientation(LinearLayout.VERTICAL);
            button.setGravity(Gravity.CENTER);
            button.setPadding(14, 5, 14, 5);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.rgb(35, 48, 58));
            bg.setStroke(2, Color.rgb(75, 92, 104));
            bg.setCornerRadius(14);
            button.setBackground(bg);

            TextView icon = new TextView(this);
            icon.setText(t[0]);
            icon.setTextSize(24);
            icon.setGravity(Gravity.CENTER);

            TextView label = new TextView(this);
            label.setText(t[1]);
            label.setTextColor(Color.WHITE);
            label.setTextSize(9);
            label.setGravity(Gravity.CENTER);

            button.addView(icon);
            button.addView(label);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(92, 72);
            lp.setMargins(5, 0, 5, 0);
            bar.addView(button, lp);

            button.setOnClickListener(v -> {
                selected = t[1];
                if (selected.equals("PAUSAR")) {
                    world.paused = !world.paused;
                    return;
                }
                if (selected.equals("TEMPO")) {
                    world.speed = world.speed == 1 ? 2 : (world.speed == 2 ? 4 : 1);
                    return;
                }
                if (selected.equals("SALVAR")) {
                    Toast.makeText(this, "Mundo salvo!", Toast.LENGTH_SHORT).show();
                    return;
                }
                world.power = selected;
            });
        }

        scroll.addView(bar);
        root.addView(scroll);
        setContentView(root);
    }

    void updateInfo() {
        int houses = 0;
        for (int x=0;x<world.W;x++) for (int y=0;y<world.H;y++) if (world.map[x][y] == 4) houses++;
        info.setText("👥 " + world.people.size() + "   🏠 " + houses + "   👑 Reino Azul");
    }

    class WorldView extends View {
        final int W = 40, H = 58;
        int[][] map = new int[W][H];
        ArrayList<Person> people = new ArrayList<>();
        Random random = new Random();
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        boolean paused = false;
        int speed = 1;
        String power = "MOVER";
        long lastTick = 0;
        float offsetX = 0, offsetY = 0;

        final int WATER=0, GRASS=1, TREE=2, FIRE=3, HOUSE=4, SAND=5, ROCK=6;

        WorldView() {
            super(MainActivity.this);
            generateWorld();
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        void generateWorld() {
            for (int x=0; x<W; x++) for (int y=0; y<H; y++) {
                double edge = Math.min(Math.min(x, W-1-x), Math.min(y, H-1-y));
                double noise = random.nextDouble();
                if (edge < 2 || noise < 0.12) map[x][y] = WATER;
                else if (edge < 4 || noise < 0.20) map[x][y] = SAND;
                else map[x][y] = GRASS;
            }

            for (int i=0; i<110; i++) {
                int x=random.nextInt(W), y=random.nextInt(H);
                if (map[x][y]==GRASS) map[x][y]=TREE;
            }
            for (int i=0; i<18; i++) {
                int x=random.nextInt(W), y=random.nextInt(H);
                if (map[x][y]==GRASS) map[x][y]=ROCK;
            }

            buildHouse(W/2-2, H/2);
            buildHouse(W/2+3, H/2-2);
            buildHouse(W/2+1, H/2+5);

            for (int i=0;i<22;i++) {
                int x=W/2+random.nextInt(10)-5;
                int y=H/2+random.nextInt(12)-6;
                if (validLand(x,y)) people.add(new Person(x,y));
            }
        }

        boolean validLand(int x,int y) {
            return x>=0&&x<W&&y>=0&&y<H && map[x][y]!=WATER && map[x][y]!=FIRE;
        }

        void buildHouse(int x,int y) {
            if (x>=0&&x<W&&y>=0&&y<H&&map[x][y]!=WATER) map[x][y]=HOUSE;
        }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float cw = getWidth()/(float)W;
            float ch = getHeight()/(float)H;

            drawWorld(c, cw, ch);
            drawVillagePaths(c, cw, ch);

            for (Person q: people) drawPerson(c, q, cw, ch);

            drawHud(c);
            drawStatus(c);

            long now=System.currentTimeMillis();
            if (!paused && now-lastTick > 250/speed) {
                tick();
                lastTick=now;
            }
            postInvalidateDelayed(30);
        }

        void drawWorld(Canvas c, float cw, float ch) {
            for(int x=0;x<W;x++) for(int y=0;y<H;y++) {
                float l=x*cw, t=y*ch, r=(x+1)*cw+1, b=(y+1)*ch+1;
                int tile=map[x][y];

                if(tile==WATER) {
                    p.setColor(Color.rgb(35,112,190));
                    c.drawRect(l,t,r,b,p);
                    p.setColor(Color.argb(80,150,220,255));
                    c.drawRect(l,t+ch*.20f,r,t+ch*.27f,p);
                    c.drawRect(l+cw*.18f,t+ch*.62f,l+cw*.62f,t+ch*.68f,p);
                } else if(tile==SAND) {
                    p.setColor(Color.rgb(210,182,110));
                    c.drawRect(l,t,r,b,p);
                    p.setColor(Color.rgb(190,158,90));
                    c.drawCircle(l+cw*.30f,t+ch*.30f,1.5f,p);
                    c.drawCircle(l+cw*.72f,t+ch*.72f,1.5f,p);
                } else {
                    p.setColor(Color.rgb(86,164,77));
                    c.drawRect(l,t,r,b,p);
                    p.setColor(Color.rgb(112,187,86));
                    c.drawCircle(l+cw*.25f,t+ch*.30f,1.2f,p);
                    c.drawCircle(l+cw*.70f,t+ch*.68f,1.2f,p);
                }

                if(tile==TREE) drawTree(c,l,t,cw,ch);
                else if(tile==HOUSE) drawHouse(c,l,t,cw,ch);
                else if(tile==ROCK) drawRock(c,l,t,cw,ch);
                else if(tile==FIRE) drawFire(c,l,t,cw,ch);
            }
        }

        void drawTree(Canvas c,float l,float t,float cw,float ch) {
            p.setColor(Color.rgb(90,62,28));
            c.drawRect(l+cw*.43f,t+ch*.48f,l+cw*.58f,t+ch*.90f,p);
            p.setColor(Color.rgb(32,105,42));
            c.drawCircle(l+cw*.50f,t+ch*.38f,cw*.34f,p);
            p.setColor(Color.rgb(45,132,52));
            c.drawCircle(l+cw*.36f,t+ch*.50f,cw*.26f,p);
            c.drawCircle(l+cw*.64f,t+ch*.50f,cw*.26f,p);
            p.setColor(Color.rgb(75,160,65));
            c.drawCircle(l+cw*.42f,t+ch*.27f,cw*.16f,p);
        }

        void drawHouse(Canvas c,float l,float t,float cw,float ch) {
            p.setColor(Color.rgb(102,62,32));
            c.drawRect(l+cw*.18f,t+ch*.43f,l+cw*.82f,t+ch*.88f,p);
            p.setColor(Color.rgb(185,116,62));
            c.drawRect(l+cw*.24f,t+ch*.48f,l+cw*.76f,t+ch*.85f,p);
            Path roof = new Path();
            roof.moveTo(l+cw*.10f,t+ch*.48f);
            roof.lineTo(l+cw*.50f,t+ch*.10f);
            roof.lineTo(l+cw*.90f,t+ch*.48f);
            roof.close();
            p.setColor(Color.rgb(112,57,33));
            c.drawPath(roof,p);
            p.setColor(Color.rgb(70,40,25));
            c.drawRect(l+cw*.43f,t+ch*.63f,l+cw*.57f,t+ch*.88f,p);
            p.setColor(Color.rgb(180,225,255));
            c.drawRect(l+cw*.28f,t+ch*.60f,l+cw*.39f,t+ch*.72f,p);
            c.drawRect(l+cw*.61f,t+ch*.60f,l+cw*.72f,t+ch*.72f,p);
            p.setColor(Color.LTGRAY);
            c.drawRect(l+cw*.72f,t+ch*.12f,l+cw*.80f,t+ch*.35f,p);
        }

        void drawRock(Canvas c,float l,float t,float cw,float ch) {
            p.setColor(Color.rgb(90,96,95));
            c.drawCircle(l+cw*.52f,t+ch*.60f,cw*.26f,p);
            p.setColor(Color.rgb(135,140,138));
            c.drawCircle(l+cw*.45f,t+ch*.48f,cw*.18f,p);
        }

        void drawFire(Canvas c,float l,float t,float cw,float ch) {
            p.setColor(Color.argb(100,255,90,0));
            c.drawCircle(l+cw*.5f,t+ch*.58f,cw*.45f,p);
            p.setColor(Color.rgb(245,78,12));
            Path flame=new Path();
            flame.moveTo(l+cw*.50f,t+ch*.12f);
            flame.lineTo(l+cw*.25f,t+ch*.72f);
            flame.lineTo(l+cw*.50f,t+ch*.90f);
            flame.lineTo(l+cw*.76f,t+ch*.72f);
            flame.close();
            c.drawPath(flame,p);
            p.setColor(Color.rgb(255,208,45));
            c.drawCircle(l+cw*.50f,t+ch*.67f,cw*.14f,p);
        }

        void drawVillagePaths(Canvas c,float cw,float ch) {
            p.setColor(Color.argb(100,176,138,83));
            for(int x=13;x<28;x++) c.drawRect(x*cw,(H/2)*ch,(x+1)*cw,(H/2+1)*ch,p);
            for(int y=22;y<40;y++) c.drawRect((W/2)*cw,y*ch,(W/2+1)*cw,(y+1)*ch,p);
        }

        void drawPerson(Canvas c,Person q,float cw,float ch) {
            float x=(q.x+.5f)*cw, y=(q.y+.5f)*ch;
            float s=Math.min(cw,ch);
            p.setColor(q.team);
            c.drawRect(x-s*.14f,y+s*.02f,x+s*.14f,y+s*.34f,p);
            p.setColor(Color.rgb(245,201,151));
            c.drawCircle(x,y-s*.13f,s*.16f,p);
            p.setColor(Color.rgb(60,45,35));
            c.drawCircle(x,y-s*.18f,s*.17f,p);
            p.setColor(Color.WHITE);
            c.drawCircle(x-s*.055f,y-s*.13f,s*.025f,p);
            c.drawCircle(x+s*.055f,y-s*.13f,s*.025f,p);
        }

        void drawHud(Canvas c) {
            p.setColor(Color.argb(210,8,14,20));
            c.drawRoundRect(10,10,190,74,16,16,p);
            p.setColor(Color.rgb(255,198,42));
            p.setTextSize(19);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            c.drawText("MEUWORLD",22,35,p);
            p.setColor(Color.WHITE);
            p.setTextSize(12);
            c.drawText("Mundo vivo • x"+speed,22,57,p);
        }

        void drawStatus(Canvas c) {
            if (paused) {
                p.setColor(Color.argb(170,0,0,0));
                c.drawRect(0,0,getWidth(),getHeight(),p);
                p.setColor(Color.WHITE);
                p.setTextSize(30);
                p.setTextAlign(Paint.Align.CENTER);
                c.drawText("PAUSADO",getWidth()/2,getHeight()/2,p);
                p.setTextAlign(Paint.Align.LEFT);
            }
        }

        void tick() {
            for (Person q : people) {
                int nx=q.x+random.nextInt(3)-1;
                int ny=q.y+random.nextInt(3)-1;
                if(validLand(nx,ny) && map[nx][ny]!=TREE && map[nx][ny]!=ROCK && map[nx][ny]!=HOUSE) {
                    q.x=nx; q.y=ny;
                }
            }
            if(random.nextDouble()<0.035 && people.size()<80) {
                Person parent=people.get(random.nextInt(people.size()));
                people.add(new Person(parent.x,parent.y));
            }
            if(random.nextDouble()<0.02) {
                int x=W/2+random.nextInt(14)-7, y=H/2+random.nextInt(14)-7;
                if(validLand(x,y)&&map[x][y]==GRASS) buildHouse(x,y);
            }
            updateInfo();
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if(e.getAction()!=MotionEvent.ACTION_DOWN) return true;
            int x=(int)(e.getX()/getWidth()*W);
            int y=(int)(e.getY()/getHeight()*H);
            if(x<0||y<0||x>=W||y>=H) return true;

            if(power.equals("PESSOA") && validLand(x,y)) people.add(new Person(x,y));
            else if(power.equals("ÁRVORE") && validLand(x,y)) map[x][y]=TREE;
            else if(power.equals("CASA") && validLand(x,y)) buildHouse(x,y);
            else if(power.equals("FOGO")) burn(x,y,1);
            else if(power.equals("RAIO")) {
                burn(x,y,2);
                Toast.makeText(MainActivity.this,"⚡ Raio!",Toast.LENGTH_SHORT).show();
            }
            else if(power.equals("METEORO")) {
                for(int dx=-4;dx<=4;dx++) for(int dy=-4;dy<=4;dy++) {
                    if(dx*dx+dy*dy<=16) {
                        int xx=x+dx, yy=y+dy;
                        if(xx>=0&&xx<W&&yy>=0&&yy<H) map[xx][yy]=WATER;
                    }
                }
                people.removeIf(q -> (q.x-x)*(q.x-x)+(q.y-y)*(q.y-y)<20);
                Toast.makeText(MainActivity.this,"☄️ Impacto!",Toast.LENGTH_SHORT).show();
            }
            updateInfo();
            return true;
        }

        void burn(int x,int y,int radius) {
            for(int dx=-radius;dx<=radius;dx++) for(int dy=-radius;dy<=radius;dy++) {
                if(dx*dx+dy*dy<=radius*radius) {
                    int xx=x+dx, yy=y+dy;
                    if(xx>=0&&xx<W&&yy>=0&&yy<H&&map[xx][yy]!=WATER) map[xx][yy]=FIRE;
                }
            }
            people.removeIf(q -> Math.abs(q.x-x)<=radius && Math.abs(q.y-y)<=radius);
        }

        class Person {
            int x,y,team;
            Person(int X,int Y) {
                x=X; y=Y;
                team=random.nextBoolean()?Color.rgb(58,118,205):Color.rgb(190,74,65);
            }
        }
    }
}
