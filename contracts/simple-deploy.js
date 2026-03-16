const { ethers } = require("ethers");
const fs = require("fs");

async function main() {
    // Connect to Ganache
    const provider = new ethers.JsonRpcProvider("http://127.0.0.1:7545");
    
    // Use our account as the deployer
    const privateKey = "0xfb403f8dd4421bf48f6b39a66b628f39f0e2aa02743f2a360206c88666c7f1e4";
    const wallet = new ethers.Wallet(privateKey, provider);
    
    console.log("Deploying with account:", wallet.address);
    
    // Read the compiled contract
    const contractPath = "./artifacts/contracts/CredentialContract.sol/CredentialContract.json";
    const contractJson = JSON.parse(fs.readFileSync(contractPath, 'utf8'));
    
    // Create contract factory
    const contractFactory = new ethers.ContractFactory(
        contractJson.abi,
        contractJson.bytecode,
        wallet
    );
    
    console.log("Deploying CredentialContract...");
    
    // Deploy the contract
    const contract = await contractFactory.deploy();
    await contract.waitForDeployment();
    
    const contractAddress = await contract.getAddress();
    console.log("CredentialContract deployed to:", contractAddress);
    console.log("Transaction hash:", contract.deploymentTransaction.hash);
    
    // Verify deployment
    const owner = await contract.owner();
    console.log("Contract owner:", owner);
    
    // Authorize the deployer as an issuer (since they are the owner)
    console.log("Authorizing deployer as issuer...");
    const authTx = await contract.authorizeIssuer(wallet.address);
    await authTx.wait();
    console.log("Deployer authorized as issuer");
    
    // Verify authorization
    const isAuthorized = await contract.isAuthorizedIssuer(wallet.address);
    console.log("Is deployer authorized:", isAuthorized);
    
    return contractAddress;
}

main()
    .then((address) => {
        console.log("✅ Deployment and authorization completed successfully!");
        console.log("Contract address:", address);
        process.exit(0);
    })
    .catch((error) => {
        console.error("❌ Deployment failed:", error);
        process.exit(1);
    });