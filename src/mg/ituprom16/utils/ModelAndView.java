package mg.ituprom16.utils;

import java.util.HashMap;

public class ModelAndView {
    private String url;
    private HashMap<String, Object> data;

    public String getUrl() {
        return this.url;
    }

    public HashMap<String, Object> getData() {
        return this.data;
    }

    public void setData(HashMap<String, Object> data) {
        this.data = data;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public ModelAndView(String url) {
        this.setUrl(url);
        this.data = new HashMap<>();
    }

    public void addObject(String key, Object valueObject) {
        HashMap<String, Object> map = this.getData();
        map.put(key, valueObject);
    }

    public Object getObject(String keyString) {
        HashMap<String, Object> map = this.getData();
        return map.get(keyString);
    }
}
