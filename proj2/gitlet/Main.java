package gitlet;

import java.sql.SQLException;

/** Driver class for Gitlet, a subset of the Git version-control system.
 *  @author TODO
 */
public class Main {


    public static void main(String[] args) throws SQLException, ClassNotFoundException {
        // TODO: what if args is empty?

        if (args.length == 0){
            System.out.println("Please enter a command.");
            return;
//        }else if (!Repository.GITLET_DIR.exists()){
//            System.out.println("Not in an initialized Gitlet directory.");
//            return;
        }
        if (!Repository.isInitialized()&&!args[0].equals("init")) {
            System.out.println("Not in an initialized Gitlet directory.");
            return; // 如果没有初始化，直接返回，停止执行其他命令
        }
        String firstArg = args[0];

        switch(firstArg) {
            case "init":

                Repository.init();
                break;
            case "add":
                Repository.add(args[1]);

                break;
            case "commit":
                if (args.length>=2&&!args[1].trim().isEmpty()){
                    Repository.commit(args[1]);
                }else {
                    System.out.println("Please enter a commit message.");
                }
                break;
            case "rm":
                Repository.rm2(args[1]);
                break;
            case "log":
                Repository.log();
                break;
            case "global-log":
                Repository.globalLog();
                break;
            case "find":
                Repository.find(args[1]);
                break;
            case "status":
                Repository.status();
                break;
            case "checkout":

                if (args.length == 2) {
                    // `checkout [branch name]`
                    String branchName = args[1];
                    Repository.checkout3(branchName);
                } else if (args.length == 3 && args[1].equals("--")) {
                    // `checkout -- [file name]`
                    String fileName = args[2];
                    Repository.checkout1(fileName);
                } else if (args.length == 4 && args[2].equals("--")) {
                    // `checkout [commit id] -- [file name]`
                    String commitId = args[1];
                    String fileName = args[3];
                    Repository.checkout2(commitId, fileName);
                }else{
                    System.out.println("Incorrect operands.");
                }

                break;
            case "branch":
                Repository.branch(args[1]);
                break;
            case "rm-branch":
                Repository.rm_branch(args[1]);
                break;
            case "reset":
                Repository.reset(args[1]);
                break;
            case "merge":
                Repository.merge(args[1]);
                break;
            case "gui":
                // 启动GUI界面
                javax.swing.SwingUtilities.invokeLater(() -> {
                    new GitletGUI().setVisible(true);
                });
                System.out.println("GUI started.");
                break;
            case "stats":
                Repository.showStatistics();
                break;
            case "hot-files":
                Repository.showHotFiles();
                break;
            case "history":
                Repository.showUserHistory();
                break;
            case "import-history":
                Repository.importExistingData();
                break;
            case "remote":
                if (args.length < 2) {
                    System.out.println("用法: remote <command> [args...]");
                    System.out.println("命令: add, remove, list");
                    break;
                }
                String remoteCommand = args[1];
                switch (remoteCommand) {
                    case "add":
                        if (args.length >= 4) {
                            RemoteRepository.addRemote(args[2], args[3]);
                        } else {
                            System.out.println("用法: remote add <name> <path>");
                        }
                        break;
                    case "remove":
                        if (args.length >= 3) {
                            RemoteRepository.removeRemote(args[2]);
                        } else {
                            System.out.println("用法: remote remove <name>");
                        }
                        break;
                    case "list":
                        RemoteRepository.listRemotes();
                        break;
                    default:
                        System.out.println("未知的remote命令: " + remoteCommand);
                }
                break;
            case "push":
                if (args.length >= 3) {
                    RemoteRepository.push(args[1], args[2]);
                } else {
                    System.out.println("用法: push <remote> <branch>");
                }
                break;
            case "pull":
                if (args.length >= 3) {
                    RemoteRepository.pull(args[1], args[2]);
                } else {
                    System.out.println("用法: pull <remote> <branch>");
                }
                break;

            default:
                System.out.println("No command with that name exists.");
        }
    }
}
