import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class StudyRoomUnavailableException extends Exception {

    public StudyRoomUnavailableException(String msg) {
        super(msg);
    }
}

class StudyRoom {
    private final int roomNumber;
    private final int capacity;
    private boolean isAvailable;

    public StudyRoom(int rmNum, int capacity) {
        this.roomNumber=rmNum;
        this.capacity=capacity;
        this.isAvailable=true;
    }

    public int getRoomNumber(){
        return roomNumber;
    }

    public int getCapacity(){
        return capacity;
    }

    public boolean isAvailable(){
        return isAvailable;
    }

    public synchronized void reserve()throws StudyRoomUnavailableException {
        if (!isAvailable) {
            throw new StudyRoomUnavailableException("Room "+ roomNumber+" is already reserved.");
        }
        isAvailable=false;
        System.out.println(Thread.currentThread().getName()+" reserved Room "+roomNumber);
    }

    public synchronized void release(){
        isAvailable=true;
        System.out.println(Thread.currentThread().getName()+" released Room "+roomNumber);
    }
}

class POS {
    private final List<StudyRoom> rms;

    public POS(){
        rms= new ArrayList<>();
    }

    public void addRoom(StudyRoom room) {
        rms.add(room);
    }

    public List<StudyRoom> getRooms(){
        return rms;
    }

    public StudyRoom getRandomAvailableRoom(){
        List<StudyRoom> availableRooms=new ArrayList<>();

        for (StudyRoom rm : rms) {
            if (rm.isAvailable()) {
                availableRooms.add(rm);
            }
        }

        if (availableRooms.isEmpty()) return null;

        Random rand=new Random();
        return availableRooms.get(rand.nextInt(availableRooms.size()));
    }
}

class Student implements Runnable {
    private final POS system;

    public Student(POS system) {
        this.system=system;
    }

    @Override
    public void run(){
        try {
            System.out.println(Thread.currentThread().getName()+" is checking available rooms...");

            StudyRoom rm=system.getRandomAvailableRoom();

            if (rm!=null) {
                rm.reserve();

                Thread.sleep(1000);

                rm.release();
            } else {
                System.out.println(Thread.currentThread().getName()+" found no available rooms.");
            }

        } catch (StudyRoomUnavailableException e) {
            System.out.println(e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Thred interrupted.");
        }
    }
}

public class App {
    public static void main(String[] args) {

        POS ussrs= new POS();
        ussrs.addRoom(new StudyRoom(101, 4));
        ussrs.addRoom(new StudyRoom(102, 6));
        ussrs.addRoom(new StudyRoom(103, 8));

        // Create 3 student threads
        Thread s1=new Thread(new Student(ussrs), "Oshada");
        Thread s2=new Thread(new Student(ussrs), "Lasan");
        Thread s3=new Thread(new Student(ussrs), "Sithuka");

        // Start threads
        s1.start();
        s2.start();
        s3.start();
    }
}