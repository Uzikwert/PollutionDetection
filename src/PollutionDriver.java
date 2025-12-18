import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;

public class PollutionDriver {

    public static void main(String[] args) throws Exception {

        if (args.length < 2) {
            System.out.println("Usage: PollutionDriver <input> <output>");
            System.exit(1);
        }

        Configuration conf = new Configuration();
        
        // 100% force Local Mode (disables winutils and Hadoop installation)
        conf.set("mapreduce.framework.name", "local");
        conf.set("fs.defaultFS", "file:///");
        conf.set("yarn.app.mapreduce.am.staging-dir", "/tmp");  
        conf.set("mapreduce.jobtracker.address", "local");

        Job job = Job.getInstance(conf, "Pollution Detection");

        job.setJarByClass(PollutionDriver.class);
        job.setMapperClass(PollutionMapper.class);
        job.setReducerClass(PollutionReducer.class);

        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(Text.class);

        FileInputFormat.addInputPath(job, new Path(args[0]));
        FileOutputFormat.setOutputPath(job, new Path(args[1]));

        boolean status = job.waitForCompletion(true);
        System.exit(status ? 0 : 1);
    }
}
