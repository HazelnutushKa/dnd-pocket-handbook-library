package ru.tavern.dnd;

final class UpdateRules {
    static final String APK="tavern-release.apk";
    static final String SOURCE="https://github.com/HazelnutushKa/dnd-pocket-handbook-library/releases/download/";
    static final long LIMIT=128L*1024*1024;

    static boolean valid(String tag,String url,long size,String digest){
        return tag.matches("v[0-9]{1,6}\\.[0-9]{1,6}\\.[0-9]{1,6}")
            && url.equals(SOURCE+tag+"/"+APK) && size>0 && size<=LIMIT
            && digest.matches("sha256:[a-f0-9]{64}");
    }

    static boolean newer(String version,String installed){
        String[] x=version.replaceFirst("^v","").split("\\."),y=installed.split("\\.");
        if(x.length!=3||y.length!=3)return false;
        try{
            for(int i=0;i<3;i++){
                int delta=Integer.compare(Integer.parseInt(x[i]),Integer.parseInt(y[i]));
                if(delta!=0)return delta>0;
            }
        }catch(NumberFormatException ignored){}
        return false;
    }
}
