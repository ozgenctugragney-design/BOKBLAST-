package com.tugra.blockblast
import android.app.*;import android.os.*;import android.graphics.*;import android.graphics.drawable.*;import android.view.*;import android.content.*;import kotlin.math.*

class MainActivity:Activity(){
 override fun onCreate(b:Bundle?){super.onCreate(b);setContentView(GameView(this))}
}
class GameView(c:Context):View(c){
 val n=10; val board=Array(n){IntArray(n)}; val rnd=java.util.Random()
 var score=0;var best=0;var selected=-1;var dragX=0f;var dragY=0f;var combo=0;var gameOver=false
 var pieces=Array(3){shape()}
 val colors=intArrayOf(Color.rgb(255,82,112),Color.rgb(69,210,255),Color.rgb(255,202,72),Color.rgb(126,92,255),Color.rgb(70,225,153),Color.rgb(255,137,70))
 init{isFocusable=true;best=c.getSharedPreferences("p",0).getInt("best",0)}
 fun shape():Array<IntArray>{val a=arrayOf(arrayOf(intArrayOf(0,0)),arrayOf(intArrayOf(0,0),intArrayOf(1,0)),arrayOf(intArrayOf(0,0),intArrayOf(0,1),intArrayOf(1,1)),arrayOf(intArrayOf(0,0),intArrayOf(1,0),intArrayOf(2,0)),arrayOf(intArrayOf(0,0),intArrayOf(0,1),intArrayOf(0,2)),arrayOf(intArrayOf(0,0),intArrayOf(1,0),intArrayOf(0,1),intArrayOf(1,1)),arrayOf(intArrayOf(0,0),intArrayOf(1,0),intArrayOf(2,0),intArrayOf(1,1)),arrayOf(intArrayOf(0,0),intArrayOf(0,1),intArrayOf(0,2),intArrayOf(1,2)),arrayOf(intArrayOf(0,0),intArrayOf(1,0),intArrayOf(1,1),intArrayOf(2,1)),arrayOf(intArrayOf(0,0),intArrayOf(1,0),intArrayOf(2,0),intArrayOf(3,0)),arrayOf(intArrayOf(0,0),intArrayOf(0,1),intArrayOf(0,2),intArrayOf(0,3)),arrayOf(intArrayOf(0,0),intArrayOf(1,0),intArrayOf(2,0),intArrayOf(2,1),intArrayOf(2,2)))
 return a[rnd.nextInt(a.size)].map{it.copyOf()}.toTypedArray()}
 fun newGame(){for(r in board.indices)board[r].fill(0);score=0;combo=0;selected=-1;gameOver=false;pieces=Array(3){shape()};invalidate()}
 override fun onDraw(c:Canvas){super.onDraw(c);c.drawColor(Color.rgb(9,11,18));val w=width.toFloat();val cell=min(w*.085f,52f);val left=(w-cell*n)/2;val top=145f
 val p=Paint(Paint.ANTI_ALIAS_FLAG);p.textAlign=Paint.Align.CENTER;p.typeface=Typeface.DEFAULT_BOLD;p.textSize=28f;p.color=Color.WHITE;c.drawText("BLOCK BLAST ULTRA",w/2,55f,p);p.textSize=14f;p.color=0xffaeb6cc.toInt();c.drawText("Yapımcı Tuğra Özgenç • denediğin için tşk",w/2,82f,p);p.textSize=18f;p.color=0xffaeb6cc.toInt();c.drawText("SKOR  $score     REKOR  $best",w/2,110f,p)
 for(r in 0 until n)for(x in 0 until n){p.color=0xff202535.toInt();c.drawRoundRect(left+x*cell+2,top+r*cell+2,left+(x+1)*cell-2,top+(r+1)*cell-2,8f,8f,p);if(board[r][x]!=0){p.color=colors[board[r][x]-1];c.drawRoundRect(left+x*cell+3,top+r*cell+3,left+(x+1)*cell-3,top+(r+1)*cell-3,8f,8f,p)}}
 for(i in 0..2){val bx=w*(i+.5f)/3;drawPiece(c,p,pieces[i],bx,w*.84f+130,i==selected)}
 if(gameOver){p.color=0xcc000000.toInt();c.drawRect(0f,0f,w,height.toFloat(),p);p.color=Color.WHITE;p.textSize=34f;c.drawText("OYUN BİTTİ",w/2,height*.43f,p);p.textSize=20f;p.color=0xffbfc7db.toInt();c.drawText("Tekrar başlamak için dokun",w/2,height*.48f,p)}}
 fun drawPiece(c:Canvas,p:Paint,s:Array<IntArray>,cx:Float,cy:Float,sel:Boolean){val z=26f;val minx=s.minOf{it[0]};val maxx=s.maxOf{it[0]};val miny=s.minOf{it[1]};val maxy=s.maxOf{it[1]};val sx=cx-(maxx-minx+1)*z/2;val sy=cy-(maxy-miny+1)*z/2;p.color=if(sel)Color.WHITE else 0xff1b2030.toInt();c.drawRoundRect(cx-65,cy-58,cx+65,cy+58,18f,18f,p);p.color=colors[(s.size-1)%colors.size];for(q in s)c.drawRoundRect(sx+q[0]*z+2,sy+q[1]*z+2,sx+(q[0]+1)*z-2,sy+(q[1]+1)*z-2,7f,7f,p)}
 override fun onTouchEvent(e:android.view.MotionEvent):Boolean{if(e.action==1&&gameOver){newGame();return true};if(e.action==0){dragX=e.x;dragY=e.y;selected=((e.x/width)*3).toInt().coerceIn(0,2);invalidate();return true};if(e.action==2&&selected>=0){dragX=e.x;dragY=e.y;invalidate();return true};if(e.action==1){val w=width.toFloat();val cell=min(w*.085f,52f);val left=(w-cell*n)/2;val top=145f;val col=((e.x-left)/cell).toInt();val row=((e.y-top)/cell).toInt();place(row,col);return true};return true}
 fun place(r:Int,c:Int){if(selected !in 0..2)return;val s=pieces[selected];if(r<0||c<0||r>=n||c>=n||s.any{q->r+q[1]>=n||c+q[0]>=n||board[r+q[1]][c+q[0]]!=0}){selected=-1;invalidate();return};s.forEach{q->board[r+q[1]][c+q[0]]=selected+1};score+=s.size*10;var lines=0;for(y in 0 until n)if(board[y].all{it!=0}){board[y].fill(0);lines++};for(x in 0 until n)if((0 until n).all{board[it][x]!=0}){for(y in 0 until n)board[y][x]=0;lines++};if(lines>0){combo++;score+=lines*100+combo*50}else combo=0;pieces[selected]=shape();selected=-1;if(score>best){best=score;context.getSharedPreferences("p",0).edit().putInt("best",best).apply()};gameOver=!canMove();invalidate()}
 fun canMove():Boolean{for(s in pieces)for(r in 0 until n)for(c in 0 until n)if(s.all{q->r+q[1]<n&&c+q[0]<n&&board[r+q[1]][c+q[0]]==0})return true;return false}
}