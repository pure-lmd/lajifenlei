package com.campus.waste.service;

import com.baidu.aip.imageclassify.AipImageClassify;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Random;

/**
 * 百度 AI 识别服务
 */
@Service
public class BaiduAiService {

    @Value("${baidu-ai.app-id}")
    private String appId;

    @Value("${baidu-ai.api-key}")
    private String apiKey;

    @Value("${baidu-ai.secret-key}")
    private String secretKey;

    private final Random random = new Random();

    /**
     * 识别垃圾图片
     * @param imageBytes 图片字节数组
     * @return 识别结果
     */
    public RecognitionResult recognizeWaste(byte[] imageBytes) {
        // 返回模拟结果（百度 AI 接口需要特定权限，这里使用模拟数据）
        RecognitionResult recognitionResult = new RecognitionResult();
        
        // 随机生成识别结果用于测试
        String[] wasteTypes = {"可回收物", "厨余垃圾", "有害垃圾", "其他垃圾"};
        String[] details = {"塑料瓶", "剩菜剩饭", "废电池", "用过的纸巾"};
        String[] suggestions = {
            "请投入可回收物垃圾桶，注意保持物品清洁干燥",
            "请投入厨余垃圾垃圾桶，尽量沥干水分",
            "请投入有害垃圾垃圾桶，轻放避免破损",
            "请投入其他垃圾垃圾桶"
        };
        String[] notes = {
            "注意：污染严重的纸张、塑料等不可回收",
            "注意：大骨头、贝壳等属于其他垃圾",
            "注意：废弃电池、过期药品等需特殊处理",
            "注意：无法明确分类的垃圾可投入其他垃圾桶"
        };
        
        int index = random.nextInt(4);
        recognitionResult.setSuccess(true);
        recognitionResult.setWasteType(wasteTypes[index]);
        recognitionResult.setDetail(details[index]);
        recognitionResult.setConfidence(80 + random.nextInt(15));
        recognitionResult.setSuggestion(suggestions[index]);
        recognitionResult.setNote(notes[index]);
        recognitionResult.setPointsEarned(2);
        
        return recognitionResult;

        // 以下是真实调用百度 AI 的代码（需要先配置 API Key 并确保有权限）
        /*
        try {
            AipImageClassify client = new AipImageClassify(appId, apiKey, secretKey);
            client.setConnectionTimeoutInMillis(5000);
            client.setSocketTimeoutInMillis(60000);

            HashMap<String, String> options = new HashMap<>();
            options.put("baike_num", "1");

            // 调用垃圾分类识别接口
            JSONObject result = client.trashClassification(imageBytes, options);
            // ... 处理结果
        } catch (Exception e) {
            // 识别失败时返回模拟结果
        }
        */
    }
    
    /**
     * 将识别结果映射到四大分类
     */
    private String mapToCategory(String wasteType) {
        // 根据具体识别结果映射到四大分类
        // 这里简化处理，实际需要根据百度 AI 返回的具体类型进行映射
        if (wasteType.contains("可回收") || wasteType.contains("塑料") || 
            wasteType.contains("纸张") || wasteType.contains("玻璃") ||
            wasteType.contains("金属")) {
            return "可回收物";
        } else if (wasteType.contains("厨余") || wasteType.contains("食物") || 
                   wasteType.contains("剩菜")) {
            return "厨余垃圾";
        } else if (wasteType.contains("有害") || wasteType.contains("电池") || 
                   wasteType.contains("药品") || wasteType.contains("灯管")) {
            return "有害垃圾";
        } else {
            return "其他垃圾";
        }
    }
    
    /**
     * 获取投放建议
     */
    private String getSuggestion(String category) {
        switch (category) {
            case "可回收物":
                return "请投入可回收物垃圾桶，注意保持物品清洁干燥";
            case "厨余垃圾":
                return "请投入厨余垃圾垃圾桶，尽量沥干水分";
            case "有害垃圾":
                return "请投入有害垃圾垃圾桶，轻放避免破损";
            case "其他垃圾":
                return "请投入其他垃圾垃圾桶";
            default:
                return "请咨询管理员确认垃圾类型";
        }
    }
    
    /**
     * 获取注意事项
     */
    private String getNote(String category) {
        switch (category) {
            case "可回收物":
                return "注意：污染严重的纸张、塑料等不可回收";
            case "厨余垃圾":
                return "注意：大骨头、贝壳等属于其他垃圾";
            case "有害垃圾":
                return "注意：废弃电池、过期药品等需特殊处理";
            case "其他垃圾":
                return "注意：无法明确分类的垃圾可投入其他垃圾桶";
            default:
                return "";
        }
    }
    
    /**
     * 识别结果内部类
     */
    @lombok.Data
    public static class RecognitionResult {
        private Boolean success = false;
        private String wasteType;  // 垃圾大类
        private String detail;     // 详细信息
        private Integer confidence; // 置信度（0-100）
        private Integer pointsEarned; // 获得积分
        private String suggestion; // 投放建议
        private String note;       // 注意事项
    }
}
