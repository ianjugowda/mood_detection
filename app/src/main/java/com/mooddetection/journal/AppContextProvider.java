package com.mooddetection.journal;

import android.content.Context;

/**
 * Tiny static provider for app context where passing Context is otherwise cumbersome.
 * In production don't rely on singletons like this; inject Context.
 */
public class AppContextProvider {
    private static Context context;
    public static void init(Context ctx){ context = ctx.getApplicationContext(); }
    public static Context getContext(){ return context; }
}