const { ethers } = require("hardhat");

async function main() {
    console.log("Deploying CredentialContract...");
    
    // Get the contract factory
    const CredentialContract = await ethers.getContractFactory("CredentialContract");
    
    // Deploy the contract
    const credentialContract = await CredentialContract.deploy();
    
    // Wait for deployment to complete
    await credentialContract.waitForDeployment();
    
    const contractAddress = await credentialContract.getAddress();
    console.log("CredentialContract deployed to:", contractAddress);
    console.log("Transaction hash:", credentialContract.deploymentTransaction().hash);
    
    // Verify deployment
    const owner = await credentialContract.owner();
    console.log("Contract owner:", owner);
    
    return contractAddress;
}

// Execute deployment
main()
    .then((address) => {
        console.log("Deployment completed successfully!");
        console.log("Contract address:", address);
        process.exit(0);
    })
    .catch((error) => {
        console.error("Deployment failed:", error);
        process.exit(1);
    });