package com.gathin.tvhome;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.*;

/** Bounded, fail-closed parser for the agenda embedded by the club's official site. */
final class MillosFixtureParser {
    static final class Fixture {
        final String home, away, competition;
        final Instant kickoff;
        Fixture(String home,String away,String competition,Instant kickoff){this.home=home;this.away=away;this.competition=competition;this.kickoff=kickoff;}
    }
    static Fixture next(String html,Instant now){
        if(html==null || html.length()>1_000_000 || !html.matches("(?s).*originalGMT\\s*=\\s*-0?3\\s*;.*"))return null;
        Pattern block=Pattern.compile("<div class=\"dfMc-Module[^\"]*mc-notStarted[^\"]*\"[^>]*data-title=\"([^\"]+)\"[^>]*data-dia=\"(\\d{8})\"[^>]*data-hora=\"(\\d{2}:\\d{2})\"[^>]*>(.*?)(?=<div class=\"dfMc-Module|$)",Pattern.DOTALL);
        Matcher m=block.matcher(html);Fixture best=null;
        while(m.find()){
            Matcher names=Pattern.compile("<img[^>]*class=\"mc-teamLogo\"[^>]*alt=\"([^\"]+)\"").matcher(m.group(4));
            if(!names.find())continue;String home=names.group(1);
            if(!names.find())continue;String away=names.group(1);
            if(!home.equals("Millonarios")&&!away.equals("Millonarios"))continue;
            try{
                Instant time=LocalDateTime.parse(m.group(2)+" "+m.group(3),DateTimeFormatter.ofPattern("yyyyMMdd HH:mm")).toInstant(ZoneOffset.ofHours(-3));
                if(!time.isAfter(now))continue;
                Fixture f=new Fixture(home,away,competition(m.group(1),m.group(4)),time);
                if(best==null||time.isBefore(best.kickoff))best=f;
            }catch(java.time.DateTimeException ignored){ /* malformed provider row: never guess */ }
        }
        return best;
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
