package ApiController.java;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    // Aapka purana USGS/Smart Disaster mapping yahan rahega
    // @GetMapping("/smart-disasters") ... (Existing code)

    @GetMapping("/weather")
    public Object getWeatherData() {
        RestTemplate restTemplate = new RestTemplate();
        // OpenWeatherMap API (Free tier call for main Indian Cities)
        // Note: '7024566' aur '1275339' jaise IDs cities ke hain
        String url = "https://api.openweathermap.org/data/2.5/group?ids=1273294,1275339,1261481,1277333&units=metric&appid=826d9f8c6b75369658e4585144b6644d";
        
        try {
            return restTemplate.getForObject(url, Object.class);
        } catch (Exception e) {
            return Map.of("error", "Weather API limit reached or invalid key");
        }
    }
}
