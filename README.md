# Corda Explorer

Corda Explorer is a web-based tool for exploring Corda blockchain networks. It provides a user-friendly interface to view node information, transactions, and states on a Corda network.

## Features

- **Node Information**: View details about the connected Corda node
- **Transaction Explorer**: Browse all transactions on the network
- **State Viewer**: View all current states on the network
- **Responsive UI**: Built with React for a modern, responsive experience

## Technology Stack

- **Backend**: Spring Boot, Java
- **Frontend**: React, Vite
- **Corda Integration**: Corda RPC Client

## Prerequisites

- Java 8 or higher
- Node.js 16 or higher
- npm or yarn
- A running Corda node with RPC access enabled

## Configuration

### Prerequisite

This project is a corda client to the typical trader-demo from `https://github.com/corda/corda`.
Need to start `./samples/trader-demo/build/nodes/runnodes` first then launch this corda-explorer for blockchain navigation.

### Backend Configuration

Update the `src/main/resources/application.properties` file with your Corda node RPC details:

```properties
# Corda Node RPC Configuration
corda.node.host=localhost
corda.node.rpc.port=10006
corda.node.username=demo
corda.node.password=demo
```

### Frontend Configuration

The frontend is configured to connect to the backend at `http://localhost:8080`. If your backend is running on a different port, update the API base URL in the frontend code.

## Running the Application

### Start the Backend

```bash
./gradlew bootRun
```

### Start the Frontend

```bash
cd react
npm install
npm run dev
```

### Access the Application

Open your browser and navigate to `http://localhost:5173` to access the Corda Explorer UI.

## Building for Production

### Build the Backend

```bash
./gradlew build
```

### Build the Frontend

```bash
cd react
npm run build
```

The built frontend files will be in the `react/dist` directory, and the backend jar will be in the `build/libs` directory.

## API Endpoints

- `GET /api/me` - Get information about the connected node
- `GET /api/transactions` - Get a list of all transactions
- `GET /api/states` - Get a list of all current states

## License

This project is licensed under the MIT License - see the LICENSE file for details.
