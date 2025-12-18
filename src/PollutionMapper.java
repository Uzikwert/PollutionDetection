import java.io.IOException;
import org.apache.hadoop.io.*;
import org.apache.hadoop.mapreduce.Mapper;

public class PollutionMapper extends Mapper<LongWritable, Text, Text, Text> {

    public void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {

        String line = value.toString();
        if (line.startsWith("sensorId")) return;

        String[] f = line.split(",");
        if (f.length < 6) return;

        String sensor = f[0];
        String timestamp = f[1];
        double pm25 = Double.parseDouble(f[2]);
        double pm10 = Double.parseDouble(f[3]);
        double no2  = Double.parseDouble(f[4]);
        double co   = Double.parseDouble(f[5]);

        String status = "NORMAL";
        if (pm25 > 100 || pm10 > 150 || no2 > 30 || co > 1)
            status = "HIGH_POLLUTION";

        context.write(new Text(sensor), 
            new Text(timestamp + "," + pm25 + "," + pm10 + "," + no2 + "," + co + "," + status));
    }
}
