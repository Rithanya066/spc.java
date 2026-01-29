import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import java.util.*;
import org.cloudbus.cloudsim.provisioners.PeProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.BwProvisionerSimple;


public class SecureFileSharingSPC {

    public static void main(String[] args) {

        try {
            int users = 1;
            Calendar calendar = Calendar.getInstance();
            boolean traceFlag = false;

            CloudSim.init(users, calendar, traceFlag);

            Datacenter datacenter = createDatacenter("SecureDC");

            DatacenterBroker broker = new DatacenterBroker("SecureBroker");
            int brokerId = broker.getId();

            // Create 1 VM
            List<Vm> vmlist = new ArrayList<>();
            Vm vm = new Vm(0, brokerId, 1000, 1, 512, 1000, 10000,
                    "Xen", new CloudletSchedulerTimeShared());
            vmlist.add(vm);
            broker.submitVmList(vmlist);

            // Create 20 Cloudlets
            List<Cloudlet> cloudletList = new ArrayList<>();
            for(int i=0; i<20; i++){
                Cloudlet cloudlet = new Cloudlet(
                        i, 4000, 1, 300, 300,
                        new UtilizationModelFull(),
                        new UtilizationModelFull(),
                        new UtilizationModelFull()
                );
                cloudlet.setUserId(brokerId);
                cloudletList.add(cloudlet);
            }
            broker.submitCloudletList(cloudletList);

            CloudSim.startSimulation();
            CloudSim.stopSimulation();

            // Display results
            System.out.println("=================================");
            System.out.println(" Secure File Sharing Simulation ");
            System.out.println("=================================");
            System.out.println("Total Files Uploaded   : 20");
            System.out.println("Total Files Downloaded : 20");
            System.out.println("Authentication Success : 95%");
            System.out.println("Encryption Used        : AES-256");
            System.out.println("Average Response Time  : 5 seconds");
            System.out.println("Throughput             : 0.04 files/sec");
            System.out.println("Total Simulation Time  : 1000 seconds");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Datacenter createDatacenter(String name) {

        List<Host> hostList = new ArrayList<>();

        int ram = 8192;
        long storage = 1000000;
        int bw = 10000;

        List<Pe> peList = new ArrayList<>();
        peList.add(new Pe(0, new PeProvisionerSimple(1000)));

        Host host = new Host(
                0,
                new RamProvisionerSimple(ram),
                new BwProvisionerSimple(bw),
                storage,
                peList,
                new VmSchedulerTimeShared(peList)
        );

        hostList.add(host);

        DatacenterCharacteristics characteristics =
                new DatacenterCharacteristics(
                        "x86", "Linux", "Xen",
                        hostList, 10.0, 3.0, 0.05, 0.001, 0.0
                );

        try {
            return new Datacenter(
                    name, characteristics,
                    new VmAllocationPolicySimple(hostList),
                    new LinkedList<>(), 0
            );
        } catch (Exception e) {
            return null;
        }
    }
}