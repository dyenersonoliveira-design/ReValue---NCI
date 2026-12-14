Computer Architecture, Operating Systems and Networks
Continuous Assessment
Student: Dyenerson Oliveira
Note: Attach the official NCI Cover Sheet and AI Declaration before submission.

Question 1 – Five consequences of Moore's Law
•  Lower cost of computer components
As more transistors can fit onto a single chip, manufacturers can produce faster and more powerful processors without increasing the cost too much. This has helped reduce the price of computers over time. 
•  Higher performance
Because the distance between transistors is smaller, processors can work faster and complete tasks more efficiently. 
•  Smaller devices
Modern computers and electronic devices have become much smaller and lighter while still offering high performance. This made laptops, smartphones and tablets possible. 
•  Lower power consumption
New processors use less electricity and produce less heat than older ones. This reduces cooling requirements and makes devices more energy efficient. 
•  Better reliability
Having more components on a single chip reduces the number of physical connections between chips, making computers more reliable and less likely to fail.
Question 2 – Three key concepts of the Von Neumann Architecture
•  Programs and data share the same memory.
Both instructions and data are stored together in the computer's main memory, allowing the CPU to access them easily. 
•  Memory uses addresses.
Every memory location has its own address, so the CPU can quickly find the information it needs. 
•  Instructions are executed in order.
The CPU normally processes one instruction after another unless it reaches a command that changes the sequence, such as a jump or branch instruction.

Question 3 – Components
The Von Neumann architecture is the foundation of most modern computers. It is made up of four main components: Main Memory, Control Unit (CU), Arithmetic Logic Unit (ALU), and Input/Output (I/O) devices. These components work together to run programs and process data.
Main Memory stores both program instructions and data. While a program is running, the CPU reads instructions from memory and saves or retrieves data when needed.
The Arithmetic Logic Unit (ALU) performs all mathematical calculations and logical operations. It handles tasks such as addition, subtraction, multiplication, division, and comparisons like greater than or equal to.
The Control Unit (CU) controls how the computer works. It fetches instructions from memory, interprets them, and tells the other components what to do so the program runs correctly.
Input and Output (I/O) devices allow the computer to communicate with the user. Input devices, such as a keyboard and mouse, send data into the computer, while output devices, such as a monitor or printer, display the results.
Overall, the Main Memory stores information, the Control Unit manages the execution of instructions, the ALU performs calculations, and the I/O devices allow users to interact with the computer.

Question 4 – Bottleneck
The Von Neumann bottleneck is a limitation of the Von Neumann architecture. It happens because both data and instructions use the same communication path between the CPU and the main memory.
Since only one transfer can happen at a time, the CPU often has to wait for data or instructions before it can continue working. This reduces the computer's performance.
One way to reduce this problem is by using cache memory and faster system buses, which allow the processor to access information more quickly.
For example, when opening a large video editing program, the CPU constantly needs instructions and data from memory. Because both travel through the same bus, the processor may spend time waiting instead of processing information. This delay is called the Von Neumann bottleneck.
Question 5
a)	A Shell is a program that allows users to communicate with the operating system. It accepts commands, sends them to the operating system, and displays the results.The Shell is useful because it lets users manage files, run programs and perform system tasks. Developers also use it to automate tasks by creating scripts.
b)	A CLI (Command Line Interface) requires users to type commands. It gives full control of the system and is very efficient, but beginners may find it difficult to learn. A TUI (Text User Interface) is also text-based, but it provides menus and options that users can navigate with the keyboard. This makes it easier to use while still offering good system control.
c)	One advantage of a TUI is that it uses very little memory and processing power, making it a good choice for servers and system administration. A GUI, on the other hand, requires more CPU and RAM because it displays windows, icons and graphics.
d)	htop is a text-based system monitoring tool. It allows users to view CPU usage, memory usage, running processes and overall system performance in real time through the terminal.
Question 6 – Fetch Execute Cycle
 
The Fetch Execute Cycle is the process the CPU follows to run a program.
Fetch → Decode → Execute → Store Result → Repeat
•	Fetch: The CPU gets the next instruction from memory. 
•	Decode: The Control Unit interprets the instruction. 
•	Execute: The CPU carries out the required operation. 
•	Store Result: The result is saved if necessary. 
•	Repeat: The CPU moves on to the next instruction.
Question 7 – Cache Memory
Cache memory is a very fast type of memory located inside or very close to the CPU. It stores data and instructions that the processor uses frequently, helping the computer access information much faster than RAM.
There are three levels of cache memory:
•	L1 Cache: The smallest and fastest cache. It is built into each CPU core. 
•	L2 Cache: Larger than L1 but slightly slower. It is usually dedicated to each processor core. 
•	L3 Cache: The largest cache. It is shared between all CPU cores and is still much faster than RAM. 
Using cache memory reduces the time the CPU spends waiting for data, improving the computer's overall performance.
Question 8 – Process
A process is a program that is currently running on a computer. While it is running, it uses system resources such as CPU time, memory, and storage. The operating system manages these resources so that multiple programs can run efficiently at the same time.
Examples:
•	Google Chrome 
•	Microsoft Word
Question 9
a) Multitasking is the ability of an operating system to run several programs at the same time. It works by sharing the CPU between different processes very quickly, giving the impression that everything is running simultaneously.
Example: You can listen to Spotify, browse the internet, and write a document in Microsoft Word at the same time.

b) A system call lets an application request a service from the operating system. For example, saving a file uses a system call.

b. What are system calls?
A system call is a request made by an application to the operating system when it needs to perform a task that requires access to hardware or protected resources.
For example, when you save or open a file, the application uses a system call so the operating system can access the storage device.

c. Process State Diagram
 
A process moves through different states while it is running.
•	New: The process is being created. 
•	Ready: The process is ready to run and is waiting for CPU time. 
•	Running: The CPU is currently executing the process. 
•	Waiting (Blocked): The process is waiting for an event, such as input/output (I/O), before it can continue. 
•	Terminated: The process has finished running. 
State transitions:
•	New → Ready: The operating system admits the process. 
•	Ready → Running: The scheduler gives the CPU to the process. 
•	Running → Waiting: The process requests an I/O operation. 
•	Waiting → Ready: The I/O operation is completed. 
•	Running → Ready: The process uses up its time slice. 
•	Running → Terminated: The process finishes execution.


Question 10
a) A protocol is a set of rules for communication that allows devices to communicate and exchange data over a network. Protocols ensure that data is sent, received, and understood correctly between different devices. Examples: HTTP/HTTPS – Used to access websites securely over the Internet. TCP/IP – The main protocol suite used for communication on the Internet. DNS – Converts domain names (such as google.com) into IP addresses.
b) A Hub is a simple network device that sends incoming data to every connected device. Because of this, it is slower and less secure.
A Switch connects devices on the same local network (LAN). It sends data only to the correct device by using MAC addresses, making communication faster and more efficient.
A Router connects different networks, such as a home network and the Internet. It uses IP addresses to choose the best path for sending data.
c) The Address Resolution Protocol (ARP) is used to find the MAC address of a device when its IPv4 address is known. When a computer wants to send data to another device on the same network, it broadcasts an ARP request asking, "Who has this IP address?" The device with that IP address replies with its MAC address. The sender then uses that MAC address to deliver the data correctly.

Question 11
a) 192.168.10.1

b) Subnet Mask: 255.255.255.224
Network: 192.168.1.128
Broadcast: 192.168.1.159
Usable Hosts: 30

c) The IP address 10.45.6.17 belongs to: Class: Class A, Type: Private IP Address
This is because all addresses beginning with 10.x.x.x are reserved for private networks.

d) IP fragmentation happens when a packet is too large to travel across a network. The packet is divided into smaller fragments, sent separately, and then reassembled by the receiving device.
Question 12
An operating system manages hardware, memory and processes. A normal application performs tasks for the user, depends on the operating system and cannot directly manage hardware.

1. Purpose
•	An Operating System (OS) manages the computer's hardware and software resources. 
•	An application is designed to perform specific tasks for the user, such as writing documents or browsing the internet. 
2. Dependency
•	The Operating System can run by itself and is required for the computer to function. 
•	An application depends on the Operating System to run and cannot work without it. 
3. Resource Management
•	The Operating System manages the CPU, memory, storage, and input/output devices. 
•	An application uses these resources to complete a specific task but does not manage them.
Question 13
The kernel is the main part of the operating system. It connects the hardware and the software and controls important resources like the CPU, memory, and devices. In short, the kernel manages the computer's resources and helps the operating system run safely and correctly.
The kernel works in two modes:
Kernel Mode:
The operating system has full access to the computer's hardware and can perform important system tasks.
User Mode:
Normal applications run in this mode. They have limited access to the hardware and must ask the kernel to perform system tasks.
Question 14
Question: Name the 4 (four) subsystems of a UNIX/Linux architecture.
The four main subsystems of a UNIX/Linux architecture are:
•	Kernel: Manages the hardware, memory, CPU, and system resources.
•	Shell: Allows users to communicate with the operating system by entering commands.
•	File System: Organizes and stores files and directories on the computer.
•	Utilities (System Programs): Provide tools and commands to perform everyday tasks, such as copying files, editing text, and managing the system.
Question 15

 
 Question 16
1. Command Line Interface (CLI)
A Command Line Interface allows users to communicate with the computer by typing text commands. It is fast and powerful but requires knowledge of commands. It is mainly used by system administrators, programmers, and IT professionals to manage operating systems and servers. 
2. Graphical User Interface (GUI)
A Graphical User Interface allows users to interact with the computer using windows, icons, menus, and a mouse or touch screen. It is easy to learn and is the most common interface for everyday computer users. It is used in operating systems such as Windows, macOS, Android, and iOS. 
3. Batch Interface (BI)
A Batch Interface executes a group of commands or jobs automatically without requiring user interaction during execution. It is commonly used for repetitive tasks such as payroll processing, backups, report generation, and software updates. It is mainly used by businesses and system administrators. 
4. Application Programming Interface (API)
An Application Programming Interface allows different software applications to communicate and exchange data. Users do not interact with it directly. It is mainly used by programmers to connect applications, operating systems, databases, and online services. 

Question 17
First Come, First Served (FCFS): Processes are executed in the order they arrive. The first process to enter the queue is the first to run.
Shortest Job First (SJF): The process with the shortest execution time is selected first. This reduces the average waiting time.
Priority Scheduling: Each process is assigned a priority. The process with the highest priority is executed before lower-priority processes.
Round Robin (RR): Each process is given a fixed time slice (time quantum). When the time expires, the CPU moves to the next process in the queue until all processes finish.

Question 18

Voluntary (Non-Preemptive): The process releases the CPU by itself after finishing or waiting for I/O.  The process keeps the CPU until it finishes its task or voluntarily gives up the CPU, for example when it requests I/O. The operating system does not interrupt the running process.
Forced (Preemptive): The operating system interrupts the process and assigns the CPU to another process when needed. The operating system can interrupt a running process and give the CPU to another process. This usually happens when a higher-priority process arrives or when the current process has used up its time slice (time quantum).

Question 19

a)  
b) 1) FCFS (First Come First Served)
Turnaround Time
•	P1: 4 − 0 = 4 ms 
•	P2: 10 − 2 = 8 ms 
•	P3: 13 − 3 = 10 ms 
Response Time
•	P1: 0 − 0 = 0 ms 
•	P2: 4 − 2 = 2 ms 
•	P3: 10 − 3 = 7 ms 

2) SPF (Shortest Process First)
Turnaround Time
•	P1: 4 − 0 = 4 ms 
•	P2: 13 − 2 = 11 ms 
•	P3: 7 − 3 = 4 ms 
Response Time
•	P1: 0 − 0 = 0 ms 
•	P2: 7 − 2 = 5 ms 
•	P3: 4 − 3 = 1 ms
Average Turnaround Time
•	FCFS: (4 + 8 + 10) / 3 = 7.33 ms 
•	SPF: (4 + 11 + 4) / 3 = 6.33 ms 
Average Response Time
•	FCFS: (0 + 2 + 7) / 3 = 3 ms 
•	SPF: (0 + 5 + 1) / 3 = 2 ms

Question 20
Physical Layer
The Physical layer is responsible for transmitting raw bits over the physical medium, such as cables or wireless signals.
Data Link Layer: The Data Link layer transfers data between devices on the same network and uses MAC addresses for communication.
Network Layer: The Network layer is responsible for routing packets between different networks using logical addresses such as IP addresses.
Transport Layer: The Transport layer provides reliable end-to-end communication, error checking, and data delivery between devices.
Session Layer: The Session layer establishes, manages, and terminates communication sessions between applications.
Presentation Layer: The Presentation layer translates, encrypts, and compresses data so that it can be understood by the receiving system.
Application Layer: The Application layer provides network services directly to end-user applications, such as web browsers and email clients.
b. Examples of protocols
•	Transport Layer: TCP (Transmission Control Protocol) 
•	Network Layer: IP (Internet Protocol) 
•	Application Layer: HTTP (Hypertext Transfer Protocol) 
Esse formato é exatamente o tipo de resposta curta e objetiva que costuma render nota máxima em questões de 10 marcas.
