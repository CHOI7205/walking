package org.bareunwalking.app;
import android.content.SharedPreferences;
import android.os.SystemClock;
import java.util.*;

public final class TimerTest {
    private static int checks;
    private static void check(boolean yes,String label) { if(!yes)throw new AssertionError(label);checks++; }
    public static void main(String[] args) {
        Memory prefs=new Memory();WalkStore store=new WalkStore(prefs);
        check(!store.isRunning()&&store.elapsedMs()==0,"empty session");
        store.start();SystemClock.now+=5000;
        check(store.isRunning()&&store.elapsedMs()==5000,"active elapsed time");
        store.start();SystemClock.now+=1000;
        check(store.elapsedMs()==6000,"duplicate start retains original start");
        store.pause();SystemClock.now+=10000;
        check(!store.isRunning()&&store.elapsedMs()==6000,"paused time excludes waiting");
        WalkStore recreated=new WalkStore(prefs);
        check(recreated.elapsedMs()==6000,"activity recreation retains paused session");
        recreated.start();SystemClock.now+=2000;
        check(recreated.elapsedMs()==8000,"resume adds second segment");
        WalkStore runningRecreated=new WalkStore(prefs);
        check(runningRecreated.isRunning()&&runningRecreated.elapsedMs()==8000,"process recreation retains active session");
        prefs.edit().putLong("boot",0).apply();
        check(!runningRecreated.isRunning()&&runningRecreated.elapsedMs()==6000,"reboot invalidates unfinished segment and keeps paused time");
        check("00:00:00".equals(WalkStore.duration(-1)),"nonnegative display");
        check("01:01:01".equals(WalkStore.duration(3661000)),"hours minutes seconds");
        System.out.println("PASS: "+checks+" timer checks (no history-save or device UI coverage)");
    }
    static final class Memory implements SharedPreferences {
        final Map<String,Object> values=new HashMap<>();
        public Map<String,?> getAll(){return new HashMap<>(values);}
        public String getString(String k,String d){return (String)values.getOrDefault(k,d);}
        @SuppressWarnings("unchecked") public Set<String> getStringSet(String k,Set<String>d){return (Set<String>)values.getOrDefault(k,d);}
        public int getInt(String k,int d){return (Integer)values.getOrDefault(k,d);}
        public long getLong(String k,long d){return (Long)values.getOrDefault(k,d);}
        public float getFloat(String k,float d){return (Float)values.getOrDefault(k,d);}
        public boolean getBoolean(String k,boolean d){return (Boolean)values.getOrDefault(k,d);}
        public boolean contains(String k){return values.containsKey(k);}
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l){}
        public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l){}
        public Editor edit(){return new Editor(){
            public Editor putString(String k,String v){values.put(k,v);return this;}
            public Editor putStringSet(String k,Set<String>v){values.put(k,v);return this;}
            public Editor putInt(String k,int v){values.put(k,v);return this;}
            public Editor putLong(String k,long v){values.put(k,v);return this;}
            public Editor putFloat(String k,float v){values.put(k,v);return this;}
            public Editor putBoolean(String k,boolean v){values.put(k,v);return this;}
            public Editor remove(String k){values.remove(k);return this;}
            public Editor clear(){values.clear();return this;}
            public boolean commit(){return true;}
            public void apply(){}
        };}
    }
}
