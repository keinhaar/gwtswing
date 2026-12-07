package de.exware.gwtswing.swing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import de.exware.gplatform.GPlatform;
import de.exware.gplatform.GPlatform.Callback;
import de.exware.gplatform.log.Log;
import de.exware.gplatform.log.LogFactory;
import de.exware.gplatform.style.GPStyleSheet;
import de.exware.gwtswing.awt.GColor;
import de.exware.gwtswing.awt.GFont;
import de.exware.gwtswing.awt.GInsets;
import de.exware.gwtswing.swing.plaf.ComponentUI;

public class GUIManager
{
    private static Map<Object, Object> resources = new HashMap<>();
    private static Map<Object, Object> uiResources = new HashMap<>();
    private static boolean isInitialized;
    private static GLookAndFeel lookAndFeel = null;
    private static Log LOG = LogFactory.getLog(GUIManager.class);
    
    static
    {
    	try
    	{
    		GPlatform.getInstance().loadData(GPlatform.getInstance().getModuleBaseURL()
    				+ "localization/de.exware.gwtswing.properties", new Callback()
	            {
	                @Override
	                public void onError(Throwable exception)
	                {
                        isInitialized = true;
	                    GPlatform.getInstance().alert("" + exception);
	                }
	
	                @Override
	                public void onSuccess(int statuscode, String data)
	                {
	                    if (statuscode == 200)
	                    {
	                        String text = data;
	                        String[] strings;
	                        if(text.contains("\\r"))
	                        {
	                            strings = text.split("\\r");
	                        }
	                        else
	                        {
	                            strings = text.split("\\n");
	                        }
	                        for (int i = 0; i < strings.length; i++)
	                        {
	                            String[] prop = strings[i].trim().split("=");
	                            if (prop.length == 2)
	                            {
	                                String value = prop[1];
	                                while (value.endsWith("\\"))
	                                {
	                                    value = value.substring(0, value.length() - 1) + strings[++i];
	                                }
	                                resources.put(prop[0], value);
	                            }
	                        }
	                        isInitialized = true;
	                    }
	                }
	            });
        }
        catch (Exception e)
        {
            Logger.getLogger(GUIManager.class.getName()).severe("Unable to load localization: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static final void resetCache()
    {
        uiResources.clear();
    }
    
    public static GColor getColor(Object key)
    {
        GColor col = (GColor) uiResources.get(key);
        if(col == null)
        {
            String k = key.toString();
            int index = k.indexOf('/');
            String cssrule = k.substring(0, index);
            String property = k.substring(index+1);
            String c = GPStyleSheet.getColor(cssrule, property);
            col = GColor.decode(c);
            uiResources.put(key, col);
        }
        return col;
    }

    public static GFont getFont(Object key)
    {
        GFont font = (GFont) uiResources.get(key);
        if(font == null)
        {
            String k = key.toString();
            int index = k.indexOf('/');
            String cssrule = k.substring(0, index);
            int size = GPStyleSheet.getInt(cssrule, "font-size");
//            if(GUtilities.getDevicePixelRatio() != 1)
//            {
//                double scaling = GUtilities.getDevicePixelRatio();
//                size = (int) (size * scaling);
//                GwtGPStyleSheet.setPixel(cssrule, "font-size", size);
//            }
            String family = GPStyleSheet.getProperty(cssrule,"font-family");
            font = new GFont(family, GFont.PLAIN, size);
            uiResources.put(key, font);
        }
        return font;
    }

    public static boolean isInitialized(Object key)
    {
        return resources.get(key) != null;
    }

    public static GInsets getPadding(List<String> clazznames)
    {
        String key = ".gwts-" + clazznames.get(0) + "/padding-Key";
        GInsets padding = (GInsets) uiResources.get(key);
        if(padding == null && uiResources.containsKey(key) == false)
        {
            ClassInteger pad = getInt(".gwts-", clazznames, "padding");
            if(pad != null)
            {
                List<String>cls = new ArrayList<>();
                int index = clazznames.indexOf(pad.clazzname);
                for(int i=0;i<=index;i++)
                {
                    cls.add(clazznames.get(i));                   
                }
                clazznames = cls;
            }
            ClassInteger pl = getInt(".gwts-", clazznames, "padding-left");
            ClassInteger pr = getInt(".gwts-", clazznames, "padding-right");
            ClassInteger pb = getInt(".gwts-", clazznames, "padding-bottom");
            ClassInteger pt = getInt(".gwts-", clazznames, "padding-top");
            int ipad = pad == null ? 0 : pad.i;
            int ipl = pl == null ? ipad : pl.i;
            int ipr = pr == null ? ipad : pr.i;
            int ipt = pt == null ? ipad : pt.i;
            int ipb = pb == null ? ipad : pb.i;
            
            padding = new GInsets(ipt, ipl, ipb, ipr);
            uiResources.put(key, padding);
        }
        return padding;
    }
    
    public static GInsets getBorderSize(List<String> clazznames)
    {
        String key = ".gwts-" + clazznames.get(0) + "/border-width-Key";
        GInsets border = (GInsets) uiResources.get(key);        
        if(border == null && uiResources.containsKey(key) == false)
        {
            ClassInteger bord = getInt(".gwts-", clazznames, "border-width");
            if(bord != null)
            {
                List<String>cls = new ArrayList<>();
                int index = clazznames.indexOf(bord.clazzname);
                for(int i=0;i<=index;i++)
                {
                    cls.add(clazznames.get(i));                   
                }
                clazznames = cls;
            }
            ClassInteger bl = getInt(".gwts-", clazznames, "border-left-width");
            ClassInteger br = getInt(".gwts-", clazznames, "border-right-width");
            ClassInteger bb = getInt(".gwts-", clazznames, "border-bottom-width");
            ClassInteger bt = getInt(".gwts-", clazznames, "border-top-width");
            int ibord = bord == null ? 0 : bord.i;
            int ibl = bl == null ? ibord : bl.i;
            int ibr = br == null ? ibord : br.i;
            int ibt = bt == null ? ibord : bt.i;
            int ibb = bb == null ? ibord : bb.i;
            
            border = new GInsets(ibt, ibl, ibb, ibr);
            uiResources.put(key, border);
        }
        return border;
    }

    static class ClassInteger
    {
        String clazzname;
        Integer i;
    }
    
    protected static ClassInteger getInt(String prefix, List<String> clazznames, String rule)
    {
        Integer i = null;
        ClassInteger ci = null;
        for(int c=0;c<clazznames.size();c++)
        {
            String cssrule = prefix + clazznames.get(c);
            String key = cssrule + "/" + rule;
            i = (Integer) uiResources.get(key);
            if(i == null && uiResources.containsKey(key) == false)
            {
                i = GPStyleSheet.getInt(cssrule, rule);
//                if("border-left-width".equals(rule) && clazznames.contains("GMenu"))
//                {
//                    LOG.debug(prefix + clazznames.get(c) + "-border-width: " + i);
//                }
                uiResources.put(key, i);
            }
            if(i != null)
            {
                ci = new ClassInteger();
                ci.i = i;
                ci.clazzname = clazznames.get(c);
                break;
            }
        }
        return ci;
    }
    
    /**
     * Liefert einen internen lokalisierungs String für GWTSwing.
     * Wird z. B. für OK und Cancel Texte verwendet. 
     * @param string
     * @return
     */
    public static String getString(String string)
    {
        return (String) resources.get(string);
    }

    public static boolean isInitialized()
    {
        return isInitialized;
    }
    
    public static ComponentUI getUI(GComponent component)
    {
    	if(lookAndFeel != null)
    	{
    		return lookAndFeel.getDefaults().getUI(component);
    	}
    	
    	return null;
    }
    
    public static void setLookAndFeel(GLookAndFeel lookAndFeel)
    {
    	if(GUIManager.lookAndFeel != null)
    	{
    		GUIManager.lookAndFeel.uninitialize();
    	}
    	
    	lookAndFeel.initialize();
    	
    	GUIManager.lookAndFeel = lookAndFeel;
    }
}
