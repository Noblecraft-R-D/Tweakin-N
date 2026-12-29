package cn.noblecraft.tweaks;

import java.util.*;
import java.util.function.Function;

final class Shape {
    enum Cell { INSIDE, FRAME, INVALID }
    record Point(int x,int y){}
    static Set<Point> flood(Function<Point,Cell> read,int width,int height,int area){
        Set<Point> seen=new HashSet<>(),inside=new LinkedHashSet<>();
        var todo=new ArrayDeque<Point>();
        todo.add(new Point(0,0));int left=0,right=0,bottom=0,top=0;
        while(!todo.isEmpty()){
            var p=todo.removeFirst();if(!seen.add(p))continue;
            var kind=read.apply(p);
            if(kind==Cell.INVALID)return Set.of();
            if(kind==Cell.FRAME)continue;
            inside.add(p);
            left=Math.min(left,p.x);right=Math.max(right,p.x);bottom=Math.min(bottom,p.y);top=Math.max(top,p.y);
            if(right-left+1>width||top-bottom+1>height||inside.size()>area)return Set.of();
            todo.add(new Point(p.x+1,p.y));todo.add(new Point(p.x-1,p.y));
            todo.add(new Point(p.x,p.y+1));todo.add(new Point(p.x,p.y-1));
        }
        // At least one upright pair for a player to enter.
        if(inside.size()<2||inside.stream().noneMatch(p->inside.contains(new Point(p.x,p.y+1))))return Set.of();
        return inside;
    }
}
