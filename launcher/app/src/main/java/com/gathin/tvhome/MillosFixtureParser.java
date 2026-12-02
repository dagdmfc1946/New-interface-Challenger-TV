package com.gathin.tvhome;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.*;

/** Bounded, fail-closed parser for the agenda embedded by the club's official site. */
final class MillosFixtureParser {
    static final class Fixture {
        final String home, away, competition, homeId, awayId;
        final Instant kickoff;
        Fixture(String home,String away,String competition,Instant kickoff,String homeId,String awayId){this.home=home;this.away=away;this.competition=competition;this.kickoff=kickoff;this.homeId=homeId;this.awayId=awayId;}
    }
    static Fixture next(String html,Instant now){
        if(html==null || html.length()>1_000_000 || !html.matches("(?s).*originalGMT\\s*=\\s*-0?3\\s*;.*"))return null;
        Pattern block=Pattern.compile("<div class=\"dfMc-Module[^\"]*mc-notStarted[^\"]*\"[^>]*data-title=\"([^\"]+)\"[^>]*data-dia=\"(\\d{8})\"[^>]*data-hora=\"(\\d{2}:\\d{2})\"[^>]*>(.*?)(?=<div class=\"dfMc-Module|$)",Pattern.DOTALL);
        Matcher m=block.matcher(html);Fixture best=null;
        while(m.find()){
            Team local=team(m.group(4),"mc-homeTeam"),visitor=team(m.group(4),"mc-awayTeam");
            String home,away,homeId="",awayId="";
            if(local!=null && visitor!=null){home=local.name;away=visitor.name;homeId=local.id;awayId=visitor.id;}
            else {
                if(local!=null || visitor!=null)continue;
                Matcher names=Pattern.compile("<img[^>]*class=\"mc-teamLogo\"[^>]*alt=\"([^\"<>]{1,80})\"").matcher(m.group(4));
                if(!names.find())continue;home=names.group(1);
                if(!names.find())continue;away=names.group(1);
            }
            if(!home.equals("Millonarios")&&!away.equals("Millonarios"))continue;
            try{
                Instant time=LocalDateTime.parse(m.group(2)+" "+m.group(3),DateTimeFormatter.ofPattern("yyyyMMdd HH:mm")).toInstant(ZoneOffset.ofHours(-3));
                if(!time.isAfter(now))continue;
                Fixture f=new Fixture(home,away,competition(m.group(1),m.group(4)),time,homeId,awayId);
                if(best==null||time.isBefore(best.kickoff))best=f;
            }catch(java.time.DateTimeException ignored){ /* malformed provider row: never guess */ }
        }
        return best;
    }

    private static final class Team {
        final String name,id;
        Team(String name,String id){this.name=name;this.id=id;}
    }
    private static Team team(String row,String role){
        Matcher m=Pattern.compile("<div class=\"[^\"]*\\b"+role+"\\b[^\"]*\"([^>]*)>\\s*<img[^>]*class=\"mc-teamLogo\"[^>]*alt=\"([^\"<>]{1,80})\"").matcher(row);
        if(!m.find())return null;
        Matcher id=Pattern.compile("\\bdata-id=\"([1-9]\\d{0,5})\"").matcher(m.group(1));
        return new Team(m.group(2),id.find()?id.group(1):"");
    }

    private static String competition(String code,String row){
        String title=titlePart(row,"mc-titleFirst"),phase=titlePart(row,"mc-titleSecond");
        String normalized=Normalizer.normalize(title,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT);
        boolean league=code.equals("colombia") && (title.isEmpty() || normalized.contains("primera division"));
        Matcher season=Pattern.compile("primera division (ii|i) (20\\d{2})").matcher(normalized);
        String edition="",name;
        if(league){
            name="Liga BetPlay";
            if(season.find())edition=" "+season.group(2)+"-"+season.group(1).toUpperCase(Locale.ROOT);
        }else if(normalized.contains("copa colombia") || normalized.contains("copa betplay") || code.equals("colombia_copa")){
            name="Copa Colombia";
            Matcher year=Pattern.compile("\\b20\\d{2}\\b").matcher(title);
            if(year.find())edition=" "+year.group();
        }else return title.isEmpty()?"Competición por confirmar":title;
        String p=phase.toLowerCase(Locale.ROOT),prefix="";
        // In this provider's Colombian league, Groups A/B are the semifinal quadrangulars.
        // Require an explicit league edition; an unversioned generic group is insufficient.
        if(league&&!edition.isEmpty()&&(p.contains("cuadrangular")||p.matches("grupo [ab] - fecha \\d+")))prefix="Cuadrangulares ";
        else if(p.contains("cuartos de final"))prefix="Cuartos de final ";
        else if(p.contains("octavos de final"))prefix="Octavos de final ";
        else if(p.contains("semifinal"))prefix="Semifinales ";
        else if(p.matches("final(?:es)?(?:\\b.*)?"))prefix="Final ";
        return prefix+name+edition;
    }

    private static String titlePart(String row,String css){
        Matcher m=Pattern.compile("<span class=\""+css+"\">([^<]{1,100})</span>").matcher(row);
        return m.find()?m.group(1).replace("&amp;","&").replace("&nbsp;"," ").trim():"";
    }
}
